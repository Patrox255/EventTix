package com.eventtix.services;

import com.eventtix.dtos.location.CreateLocationSectionSubdivisionRequest;
import com.eventtix.dtos.location.CreateSeatRequest;
import com.eventtix.dtos.location.CreateSeatedSectionRequest;
import com.eventtix.dtos.location.CreateStandingSectionRequest;
import com.eventtix.entities.LocationSectionSubdivision;
import com.eventtix.entities.Seat;
import com.eventtix.entities.SeatedSection;
import com.eventtix.entities.StandingSection;
import com.eventtix.entities.user.User;
import com.eventtix.exceptions.location.*;
import com.eventtix.mappers.location.*;
import com.eventtix.repositories.LocationRepository;
import com.eventtix.repositories.LocationSectionSubdivisionRepository;
import com.eventtix.repositories.SeatRepository;
import com.eventtix.repositories.SeatedSectionRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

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

    public void isUserAllowedToManageLocationSectionSubdivision(UUID locationId, Integer userId) {
        var location = locationRepository.findLocationById(locationId).orElseThrow(
                () -> new LocationNotFoundException(locationId)
        );
        if (location.getLocationManagers().stream().noneMatch(lm -> lm.getUser().getId().equals(userId))) {
            throw new UserNotAllowedToEditLocationDataException(UserNotAllowedToEditLocationDataExceptionTypes.LOCATION_SUBDIVISION_ADDITION);
        }
    }

    @Transactional
    public LocationSectionSubdivision createLocationSectionSubdivision(CreateLocationSectionSubdivisionRequest request) {
        var location = locationRepository.findLocationById(request.getLocationId()).orElseThrow(
                () -> new LocationNotFoundException(request.getLocationId())
        );
        var locationSectionSubdivision = locationSectionSubdivisionMapper.toEntity(request);
        locationSectionSubdivision.setLocation(location);

        request.getSeatedSectionRequests().forEach(seatedSectionRequest -> {
            createSeatedSection(seatedSectionRequest, locationSectionSubdivision);
        });
        request.getStandingSectionRequests().forEach(standingSectionRequest -> {
            createStandingSection(standingSectionRequest, locationSectionSubdivision);
        });

        locationSectionSubdivision.checkForOverlapping();
        return locationSectionSubdivisionRepository.save(locationSectionSubdivision);
    }

    public StandingSection createStandingSection(
            CreateStandingSectionRequest request,
            LocationSectionSubdivision locationSectionSubdivision
    ) throws LocationSectionSubdivisionGridDefinitionRequiredException, GridSizeExceededException {
        StandingSection standingSection = standingSectionMapper.toEntity(request);

        if (locationSectionSubdivision == null) {
            locationSectionSubdivision = locationSectionSubdivisionRepository.getLocationSectionSubdivisionById(request.getLocationSectionSubdivisionId()).orElseThrow(
                    LocationSectionSubdivisionNotFoundException::new
            );
        }
        locationSectionSubdivision.isValidStandingSection(standingSection);

        locationSectionSubdivision.addStandingSection(standingSection);
        return standingSection;
    }

    public Seat createSeat(
            CreateSeatRequest request,
            SeatedSection seatedSection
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
        return seat;
    }

    public SeatedSection createSeatedSection(
            CreateSeatedSectionRequest request,
            LocationSectionSubdivision locationSectionSubdivision
    ) throws GridSizeExceededException, LocationSectionSubdivisionGridDefinitionRequiredException {
        SeatedSection seatedSection = seatedSectionMapper.toEntity(request);

        if (locationSectionSubdivision == null) {
            locationSectionSubdivision = locationSectionSubdivisionRepository.getLocationSectionSubdivisionById(request.getLocationSectionSubdivisionId()).orElseThrow(
                    LocationSectionSubdivisionNotFoundException::new
            );
        }
        locationSectionSubdivision.isValidSeatedSection(seatedSection);

        locationSectionSubdivision.addSeatedSection(seatedSection);

        var seatRequests = request.getSeatRequests();
        if (!seatRequests.isEmpty()) {
            seatRequests
                    .forEach(sr-> {
                        var seat = createSeat(sr, seatedSection);
                    });
        }

        return seatedSection;
    }
}
