package com.eventtix.locationSectionSubdivision.mappers;

import com.eventtix.locationSectionSubdivision.dtos.GridCellDto;
import com.eventtix.locationSectionSubdivision.dtos.GridDefinitionDto;
import com.eventtix.locationSectionSubdivision.entities.GridCell;
import com.eventtix.locationSectionSubdivision.entities.GridDefinition;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GridMapper {
    public GridCell toEntity(GridCellDto gridCellDto);
    GridDefinition toEntity(GridDefinitionDto gridDefinitionDto);
}
