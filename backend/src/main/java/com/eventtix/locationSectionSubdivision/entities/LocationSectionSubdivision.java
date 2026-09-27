package com.eventtix.locationSectionSubdivision.entities;

import com.eventtix.locationSectionSubdivision.dtos.LocationListSubdivsionInfoDto;
import com.eventtix.location.entities.Location;
import com.eventtix.locationSectionSubdivision.exceptions.*;
import com.eventtix.user.entities.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "location_section_subdivision")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LocationSectionSubdivision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location location;

    @Column(name = "name")
    private String name;

    @ColumnDefault("true")
    @Column(name = "active")
    @Builder.Default
    private Boolean active = true;

    @Column(name="max_capacity")
    @ColumnDefault("0")
    @Builder.Default
    private Integer maxCapacity = 0;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name="grid_width_height", columnDefinition = "jsonb")
    private GridDefinition gridDefinition;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id")
    private User creator;

    @OneToMany(mappedBy = "locationSectionSubdivision", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)
    @Builder.Default
    private Set<SeatedSection> seatedSections = new LinkedHashSet<>();

    @OneToMany(mappedBy="locationSectionSubdivision", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)
    @Builder.Default
    private Set<StandingSection> standingSections = new LinkedHashSet<>();

    public void addSeatedSection(SeatedSection seatedSection) throws GridSizeExceededException {
        seatedSections.add(seatedSection);
        seatedSection.setLocationSectionSubdivision(this);
        checkForOverlapping();
    }

    public void addStandingSection(StandingSection standingSection) throws GridSizeExceededException {
        standingSections.add(standingSection);
        standingSection.setLocationSectionSubdivision(this);
        checkForOverlapping();
    }

    // These methods are intended to validate whether the occupied cells of the sections fit within the grid definition of the subdivision
    private void isValidSection(
            List<GridCell> gridCells,
            LocationSectionSubdivisionGridDefinitionRequiredExceptionTypes type,
            GridSizeExceededExceptionTypes sizeExceededExceptionTypes,
            LocationSectionSubdivision subdivision
            ) throws
            LocationSectionSubdivisionGridDefinitionRequiredException, GridSizeExceededException {
        if (gridDefinition == null) {
            throw new LocationSectionSubdivisionGridDefinitionRequiredException(type);
        }
        for (GridCell cell : gridCells) {
            if (cell.y() >= gridDefinition.y() || cell.x() >= gridDefinition.x()) {
                throw new GridSizeExceededException(GridSizeExceededExceptionConstructorData
                        .builder()
                        .locationSectionSubdivision(subdivision)
                        .cell(cell)
                        .types(sizeExceededExceptionTypes)
                        .build());
            }
        }
    }

    public void isValidSeatedSection(SeatedSection seatedSection) throws
            LocationSectionSubdivisionGridDefinitionRequiredException, GridSizeExceededException {
        isValidSection(seatedSection.getGridCells(), LocationSectionSubdivisionGridDefinitionRequiredExceptionTypes.SEATED_SECTION_CREATION,
                GridSizeExceededExceptionTypes.SEATED_SECTION_CELL_EXCEEDS_MAX_SIZE, this);
    }

    public void isValidStandingSection(StandingSection standingSection) throws
            LocationSectionSubdivisionGridDefinitionRequiredException, GridSizeExceededException {
        isValidSection(standingSection.getGridCells(), LocationSectionSubdivisionGridDefinitionRequiredExceptionTypes.STANDING_SECTION_CREATION,
                GridSizeExceededExceptionTypes.STANDING_SECTION_CELL_EXCEEDS_MAX_SIZE, this);
    }

    public void checkForOverlapping() throws GridSizeExceededException {
        Set<GridCell> gridCells = new LinkedHashSet<>();
        seatedSections.forEach(seatedSection -> {
            for (GridCell cell : seatedSection.getGridCells()) {
                validateAndAddPossiblyOverlappingGridCell(gridCells, cell);
            }
        });
        standingSections.forEach(standingSection -> {
            for (GridCell cell : standingSection.getGridCells()) {
                validateAndAddPossiblyOverlappingGridCell(gridCells, cell);
            }
        });
    }

    private void validateAndAddPossiblyOverlappingGridCell(Set<GridCell> gridCells, GridCell cell) throws GridSizeExceededException {
        if (!gridCells.add(cell)) {
            throw new GridSizeExceededException(GridSizeExceededExceptionConstructorData
                    .builder()
                    .locationSectionSubdivision(this)
                    .cell(cell)
                    .types(GridSizeExceededExceptionTypes.OVERLAPPING_SECTIONS)
                    .build());
        }
    }

    public void recalculateMaxCapacity() {
        int seatedCapacity = seatedSections
                .stream()
                .map(SeatedSection::getTotalCapacity)
                .reduce(0, Integer::sum);
        int standingCapacity = standingSections
                .stream()
                .map(StandingSection::getMaxCapacity)
                .reduce(0, Integer::sum);
        maxCapacity = seatedCapacity + standingCapacity;
    }

    public LocationListSubdivsionInfoDto toLocationListSubdivisionInfoDto() {
        return new LocationListSubdivsionInfoDto(id, name);
    }
}