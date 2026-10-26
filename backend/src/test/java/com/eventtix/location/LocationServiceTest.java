package com.eventtix.location;

import com.eventtix.location.dtos.CreateLocationRequest;
import com.eventtix.location.dtos.LocationBaseDto;
import com.eventtix.location.entities.Location;
import com.eventtix.location.entities.LocationManager;
import com.eventtix.location.exceptions.SimilarLocationHasAlreadyBeenCreatedException;
import com.eventtix.user.auth.AuthService;
import com.eventtix.user.entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.locationtech.jts.geom.Point;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocationServiceTest {

    @Mock private LocationRepository locationRepository;
    @Mock private GeometryService geometryService;
    @Mock private LocationMapper locationMapper;
    @Mock private LocationManagerRepository locationManagerRepository;
    @Mock private AuthService authService;
    @Mock private LocationSpec locationSpec;

    @InjectMocks
    private LocationService locationService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(locationService, "overlappingLocationsDistance", 50.0);
    }

    @Test
    void shouldThrowExceptionWhenLocationOverlaps() {
        CreateLocationRequest request = new CreateLocationRequest();
        request.setLatitude(BigDecimal.valueOf(50.0));
        request.setLongitude(BigDecimal.valueOf(19.0));

        Point mockPoint = mock(Point.class);
        when(geometryService.createPoint(19.0, 50.0)).thenReturn(mockPoint);

        when(locationRepository.findLocationWithinSpecificDistanceFromPoint(mockPoint, 50.0))
                .thenReturn(Optional.of(new Location()));

        assertThrows(SimilarLocationHasAlreadyBeenCreatedException.class, () -> {
            locationService.createLocation(request);
        });

        verify(locationManagerRepository, never()).save(any());
    }

    @Test
    void shouldCreateLocationSuccessfully() {
        CreateLocationRequest request = new CreateLocationRequest();
        request.setLatitude(BigDecimal.valueOf(50.0));
        request.setLongitude(BigDecimal.valueOf(19.0));

        Point mockPoint = mock(Point.class);
        Location mappedLocation = new Location();
        User currentUser = new User();
        LocationBaseDto expectedDto = new LocationBaseDto();

        when(geometryService.createPoint(19.0, 50.0)).thenReturn(mockPoint);

        when(locationRepository.findLocationWithinSpecificDistanceFromPoint(mockPoint, 50.0))
                .thenReturn(Optional.empty());

        when(locationMapper.toEntity(request)).thenReturn(mappedLocation);
        when(authService.getCurrentUser()).thenReturn(currentUser);
        when(locationMapper.toDto(mappedLocation)).thenReturn(expectedDto);

        LocationBaseDto result = locationService.createLocation(request);

        assertNotNull(result);
        assertEquals(expectedDto, result);

        verify(locationManagerRepository, times(1)).save(any(LocationManager.class));
    }
}