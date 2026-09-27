package com.eventtix.locationSectionSubdivision;

import com.eventtix.locationSectionSubdivision.exceptions.GridSizeExceededException;
import com.eventtix.location.LocationRepository;
import com.eventtix.location.entities.Location;
import com.eventtix.locationSectionSubdivision.dtos.*;
import com.eventtix.locationSectionSubdivision.entities.GridDefinition;
import com.eventtix.user.UserService;
import com.eventtix.user.dtos.RegisterUserRequest;
import com.eventtix.user.entities.User;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class LocationSectionSubdivisionServiceIntegrationTest {
    @Autowired
    private LocationSectionSubdivisionService locationSectionSubdivisionService;
    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private UserService userService;

    private UUID existingLocationId;
    private User sampleCreator;

    private Location createValidDummyLocation() {
        var location = new Location();
        location.setCity("Test City");
        location.setAddress("123 Test St");
        location.setName("Test Name");
        location.setPostalCode("12345");
        return locationRepository.save(location);
    }

    @BeforeEach
    void setUp() {
        var location = createValidDummyLocation();
        existingLocationId = location.getId();
        var userRequest = new RegisterUserRequest();
        userRequest.setEmail("sampleuser@mail.com");
        userRequest.setPassword("12345");
        userRequest.setUsername("sampleuser");
        userRequest.setConfirmPassword("12345");
        var res = userService.registerUser(userRequest, "");
        sampleCreator = res.getUser();
    }

    @Test
    void shouldThrowExceptionWhenStandingSectionExceedsGridDimensions() {
        CreateLocationSectionSubdivisionRequest request = new CreateLocationSectionSubdivisionRequest();
        request.setLocationId(existingLocationId);
        request.setName("Sample Subdivision");

        request.setGridDefinition(new GridDefinitionDto(10, 10));
        CreateStandingSectionRequest standingSectionRequest = new CreateStandingSectionRequest();
        standingSectionRequest.setName("Sample Standing Section");
        standingSectionRequest.setMaxCapacity(500);
        standingSectionRequest.setColor("#FF5733");

        // X coordinate of 15 exceeds grid definition's width
        standingSectionRequest.setGridCells(List.of(new GridCellDto(15, 5)));
        request.setStandingSectionRequests(List.of(standingSectionRequest));

        GridSizeExceededException exceededException = assertThrows(GridSizeExceededException.class, () ->
                locationSectionSubdivisionService.createLocationSectionSubdivision(request, sampleCreator.getId()));

        assertNotNull(exceededException);
        System.out.println(exceededException.getMessage());
        assertEquals(exceededException.getMessage(), GridSizeExceededException.standingSectionCellExceedsMaxSizeMsg(15, 5, new GridDefinition(10, 10)));
    }

    @Test
    void shouldThrowExceptionWhenSeatedSectionExceedsGridDimensions() {
        CreateLocationSectionSubdivisionRequest request = new CreateLocationSectionSubdivisionRequest();
        request.setLocationId(existingLocationId);
        request.setName("Sample Subdivision");

        request.setGridDefinition(new GridDefinitionDto(10, 10));
        CreateSeatedSectionRequest seatedSectionRequest = new CreateSeatedSectionRequest();
        seatedSectionRequest.setName("Sample Standing Section");
        seatedSectionRequest.setGridDefinition(new GridDefinitionDto(5,5));
        seatedSectionRequest.setColor("#FF5733");

        // X coordinate of 15 exceeds grid definition's width
        seatedSectionRequest.setGridCells(List.of(new GridCellDto(15, 5)));
        request.setSeatedSectionRequests(List.of(seatedSectionRequest));

        GridSizeExceededException exceededException = assertThrows(GridSizeExceededException.class, () ->
                locationSectionSubdivisionService.createLocationSectionSubdivision(request, sampleCreator.getId()));

        assertNotNull(exceededException);
        assertEquals(exceededException.getMessage(), GridSizeExceededException.seatedSectionCellExceedsMaxSizeMsg(15, 5, new GridDefinition(10, 10)));
    }

    @Test
    void shouldThrowExceptionWhenSectionsOverlap() {
        CreateLocationSectionSubdivisionRequest request = new CreateLocationSectionSubdivisionRequest();
        request.setLocationId(existingLocationId);
        request.setName("Sample Subdivision");
        request.setGridDefinition(new GridDefinitionDto(10, 10));

        CreateStandingSectionRequest standingSectionRequest = new CreateStandingSectionRequest();
        standingSectionRequest.setName("Sample Standing Section");
        standingSectionRequest.setMaxCapacity(500);
        standingSectionRequest.setGridCells(List.of(new GridCellDto(5,5), new GridCellDto(6,5),  new GridCellDto(7,5)));
        standingSectionRequest.setColor("#FF5733");

        CreateStandingSectionRequest overlappingSectionRequest = new CreateStandingSectionRequest();
        overlappingSectionRequest.setName("Sample Overlapping Standing Section");
        overlappingSectionRequest.setMaxCapacity(500);
        overlappingSectionRequest.setGridCells(List.of(new GridCellDto(7,5),  new GridCellDto(8,5)));
        overlappingSectionRequest.setColor("#FF5733");

        request.setStandingSectionRequests(List.of(overlappingSectionRequest, standingSectionRequest));

        GridSizeExceededException exceededException = assertThrows(GridSizeExceededException.class, () ->
                locationSectionSubdivisionService.createLocationSectionSubdivision(request, sampleCreator.getId()));
        assertNotNull(exceededException);
        assertEquals(exceededException.getMessage(), GridSizeExceededException.overlappingSectionsMsg(7, 5));
    }
    // TODO: Overlapping seats checks
}