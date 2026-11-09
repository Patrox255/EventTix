package com.eventtix.locationSectionSubdivision;

import com.eventtix.location.exceptions.LocationNotFoundException;
import com.eventtix.location.exceptions.UserNotAllowedToEditLocationDataException;
import com.eventtix.location.exceptions.UserNotAllowedToEditLocationDataExceptionTypes;
import com.eventtix.locationSectionSubdivision.mappers.LocationSectionSubdivisionMapper;
import com.eventtix.locationSectionSubdivision.mappers.SeatMapper;
import com.eventtix.locationSectionSubdivision.mappers.SeatedSectionMapper;
import com.eventtix.locationSectionSubdivision.mappers.StandingSectionMapper;
import com.eventtix.location.*;
import com.eventtix.locationSectionSubdivision.dtos.*;
import com.eventtix.locationSectionSubdivision.entities.LocationSectionSubdivision;
import com.eventtix.locationSectionSubdivision.entities.Seat;
import com.eventtix.locationSectionSubdivision.entities.SeatedSection;
import com.eventtix.locationSectionSubdivision.entities.StandingSection;
import com.eventtix.locationSectionSubdivision.exceptions.*;
import com.eventtix.user.exceptions.UserNotFoundException;
import com.eventtix.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.UUID;

@Service
@AllArgsConstructor
public class LocationSectionSubdivisionService {
    private final StandingSectionMapper standingSectionMapper;
    private final LocationSectionSubdivisionRepository locationSectionSubdivisionRepository;
    private final SeatMapper seatMapper;
    private final SeatedSectionRepository seatedSectionRepository;
    private final LocationMapper locationMapper;
    private final SeatedSectionMapper seatedSectionMapper;
    private final SeatRepository seatRepository;
    private final LocationRepository locationRepository;
    private final LocationSectionSubdivisionMapper locationSectionSubdivisionMapper;
    private final UserRepository userRepository;

    // TODO: Instead of automatically creating and submitting new subdivisions non location managers should be allowed to
    // TODO: upload proposals which then could be submitted by managers
    public void isUserAllowedToManageLocationSectionSubdivision(UUID locationId, Integer userId) {
        var location = locationRepository.findLocationById(locationId).orElseThrow(
                () -> new LocationNotFoundException(locationId)
        );
        if (location.getLocationManagers().stream().noneMatch(lm -> lm.getUser().getId().equals(userId))) {
            throw new UserNotAllowedToEditLocationDataException(UserNotAllowedToEditLocationDataExceptionTypes.LOCATION_SUBDIVISION_ADDITION);
        }
    }

    @Transactional
    public LocationSectionSubdivision createLocationSectionSubdivision(CreateLocationSectionSubdivisionRequest request, Integer creatorId) {
        var location = locationRepository.findLocationById(request.getLocationId()).orElseThrow(
                () -> new LocationNotFoundException(request.getLocationId())
        );
        var creator = userRepository.findById(creatorId).orElseThrow(
                () -> new UserNotFoundException(String.format("User supposed to be a subdivision creator with ID %d not found", creatorId))
        );
        var locationSectionSubdivision = locationSectionSubdivisionMapper.toEntity(request);
        locationSectionSubdivision.setLocation(location);
        locationSectionSubdivision.setCreator(creator);
        location.addLocationSectionSubdivision(locationSectionSubdivision);

        request.getSeatedSectionRequests().forEach(seatedSectionRequest -> {
            createSeatedSection(seatedSectionRequest, locationSectionSubdivision, false);
        });
        request.getStandingSectionRequests().forEach(standingSectionRequest -> {
            createStandingSection(standingSectionRequest, locationSectionSubdivision, false);
        });

        locationSectionSubdivision.checkForOverlapping();
        return locationSectionSubdivisionRepository.save(locationSectionSubdivision);
    }

    @Transactional
    public StandingSection createStandingSection(
            CreateStandingSectionRequest request,
            LocationSectionSubdivision locationSectionSubdivision,
            boolean shouldSaveSubdivisionAfterRecalculatingMaxCapacity
    ) throws LocationSectionSubdivisionGridDefinitionRequiredException, GridSizeExceededException {
        StandingSection standingSection = standingSectionMapper.toEntity(request);

        if (locationSectionSubdivision == null) {
            locationSectionSubdivision = locationSectionSubdivisionRepository.getLocationSectionSubdivisionByIdWithNestedSectionsData(request.getLocationSectionSubdivisionId()).orElseThrow(
                    LocationSectionSubdivisionNotFoundException::new
            );
        }
        locationSectionSubdivision.isValidStandingSection(standingSection);

        locationSectionSubdivision.addStandingSection(standingSection);
        recalculateMaxCapacity(null, shouldSaveSubdivisionAfterRecalculatingMaxCapacity, locationSectionSubdivision);
        return standingSection;
    }

    @Transactional
    public StandingSection createStandingSection(
            CreateStandingSectionRequest request,
            LocationSectionSubdivision locationSectionSubdivision
    ) throws LocationSectionSubdivisionGridDefinitionRequiredException, GridSizeExceededException {
        return createStandingSection(request, locationSectionSubdivision, true);
    }

    @Transactional
    public Seat createSeat(
            CreateSeatRequest request,
            SeatedSection seatedSection,
            LocationSectionSubdivision locationSectionSubdivisionWithSectionDataIfAddingManySeats,
            boolean shouldSaveSubdivisionAfterRecalculatingMaxCapacity
    ) throws GridSizeExceededException {
        Seat seat = seatMapper.toEntity(request);

        if (seatedSection == null) {
            seatedSection = seatedSectionRepository.getSeatedSectionById(request.getSeatedSectionId()).orElseThrow(
                    SeatedSectionNotFoundException::new
            );
        }
        if (!seatedSection.isValidSeat(seat)) {
            throw new GridSizeExceededException(
                    GridSizeExceededExceptionConstructorData
                            .builder()
                            .types(GridSizeExceededExceptionTypes.SEAT_EXCEEDS_SECTION_MAX_SIZE)
                            .seat(seat)
                            .seatedSection(seatedSection)
                            .build()
            );
        }

        seatedSection.addSeat(seat);

        if (seat.getSeatNumber() == null) {
            seat.setSeatNumber(seat.getNextFreeSeatNumber());
        }

        recalculateMaxCapacity(locationSectionSubdivisionWithSectionDataIfAddingManySeats == null ?
                seatedSection.getLocationSectionSubdivision().getId()
                : null, shouldSaveSubdivisionAfterRecalculatingMaxCapacity, locationSectionSubdivisionWithSectionDataIfAddingManySeats);
        return seat;
    }

    @Transactional
    public Seat createSeat(
            CreateSeatRequest request,
            SeatedSection seatedSection,
            LocationSectionSubdivision locationSectionSubdivisionWithSectionDataIfAddingManySeats
    ) throws GridSizeExceededException {
        return createSeat(request, seatedSection, locationSectionSubdivisionWithSectionDataIfAddingManySeats, true);
    }

    @Transactional
    public SeatedSection createSeatedSection(
            CreateSeatedSectionRequest request,
            LocationSectionSubdivision locationSectionSubdivision,
            boolean shouldSaveSubdivisionAfterRecalculatingMaxCapacity
    ) throws GridSizeExceededException, LocationSectionSubdivisionGridDefinitionRequiredException {
        SeatedSection seatedSection = seatedSectionMapper.toEntity(request);

        if (locationSectionSubdivision == null) {
            locationSectionSubdivision = locationSectionSubdivisionRepository.getLocationSectionSubdivisionByIdWithNestedSectionsData(request.getLocationSectionSubdivisionId()).orElseThrow(
                    LocationSectionSubdivisionNotFoundException::new
            );
        }
        locationSectionSubdivision.isValidSeatedSection(seatedSection);

        locationSectionSubdivision.addSeatedSection(seatedSection);
        recalculateMaxCapacity(null, shouldSaveSubdivisionAfterRecalculatingMaxCapacity, locationSectionSubdivision);

        var seatRequests = request.getSeatRequests();
        if (!seatRequests.isEmpty()) {
            LocationSectionSubdivision finalLocationSectionSubdivision = locationSectionSubdivision;
            seatRequests
                    .forEach(sr-> {
                        var seat = createSeat(sr, seatedSection, finalLocationSectionSubdivision, shouldSaveSubdivisionAfterRecalculatingMaxCapacity);
                    });
        }

        return seatedSection;
    }

    @Transactional
    public SeatedSection createSeatedSection(
            CreateSeatedSectionRequest request,
            LocationSectionSubdivision locationSectionSubdivision
    ) throws GridSizeExceededException, LocationSectionSubdivisionGridDefinitionRequiredException {
        return createSeatedSection(request, locationSectionSubdivision, true);
    }

    public LocationSectionSubdivision getLocationSectionSubdivisionById(Long id) {
        return locationSectionSubdivisionRepository.getLocationSectionSubdivisionByIdWithNestedSectionsData(id).orElseThrow(
                () -> new LocationSectionSubdivisionNotFoundException(id)
        );
    }

    // This only includes seats amount for seated sections in order to reduce the load required for fetching many seats data
    public LocationSectionSubdivisionDto getLocationSectionSubdivisionDtoOnlyWithSeatedSectionsSeatsAmountById(Long id) {
        var subdivision = locationSectionSubdivisionRepository.getLocationSectionSubdivisionByIdWithNestedSectionsData(id).orElseThrow(
                () -> new LocationSectionSubdivisionNotFoundException(id)
        );
        var dto = locationSectionSubdivisionMapper.toDto(subdivision);
        var seatedSections = seatedSectionRepository.getSeatedSectionsDtosBasedOnRelatedSubdivisionId(id);
        dto.setSeatedSections(new HashSet<>(seatedSections));
        return dto;
    }

    // Should be called after each noticeable change to the subdivision's capacity with transactional annotation to make
    // sure that the changes are visible within the method's scope and the max capacity is properly recalculated and saved to the database
    public void recalculateMaxCapacity(Long locationSectionSubdivisionId,
                                       boolean shouldSaveSubdivisionAfterRecalculatingMaxCapacity,
                                       LocationSectionSubdivision locationSectionSubdivisionWithNestedSectionsData) {
        if (locationSectionSubdivisionWithNestedSectionsData == null) {
            locationSectionSubdivisionWithNestedSectionsData = locationSectionSubdivisionRepository.getLocationSectionSubdivisionByIdWithNestedSectionsData(locationSectionSubdivisionId).orElseThrow(
                    () -> new LocationSectionSubdivisionNotFoundException(locationSectionSubdivisionId)
            );
        }

        locationSectionSubdivisionWithNestedSectionsData.recalculateMaxCapacity();
        if (shouldSaveSubdivisionAfterRecalculatingMaxCapacity) {
            locationSectionSubdivisionRepository.save(locationSectionSubdivisionWithNestedSectionsData);
        }
    }

    public SeatedSection getSeatedSectionWithSeatsById(Long seatedSectionId) {
        var seatedSection = seatedSectionRepository.getSeatedSectionByIdWithSeatsData(seatedSectionId).orElseThrow(
                () -> new SeatedSectionNotFoundException(seatedSectionId)
        );
        return seatedSection;
    }

    public SeatedSection getSeatedSectionWithSeatsWithinSubdivisionById(Long seatedSectionId, Long locationSectionSubdivisionId) {
        var locationSectionSubdivision = locationSectionSubdivisionRepository.getLocationSectionSubdivisionByIdWithNestedSectionsData(locationSectionSubdivisionId).orElseThrow(
                () -> new LocationSectionSubdivisionNotFoundException(locationSectionSubdivisionId)
        );
        if (!locationSectionSubdivision.getSeatedSections()
                .stream()
                .anyMatch(sr -> sr.getId().equals(seatedSectionId)))
        {
            throw new SeatedSectionNotFoundException(seatedSectionId, locationSectionSubdivision);
        }
        var seatedSection = getSeatedSectionWithSeatsById(seatedSectionId);
        return seatedSection;
     }
}
