package com.eventtix.generic;

import com.eventtix.location.GeometryService;
import com.eventtix.location.LocationRepository;
import com.eventtix.location.dtos.CreateLocationRequest;
import com.eventtix.location.entities.Location;
import com.eventtix.location.entities.LocationManager;
import com.eventtix.locationSectionSubdivision.LocationSectionSubdivisionRepository;
import com.eventtix.locationSectionSubdivision.LocationSectionSubdivisionService;
import com.eventtix.locationSectionSubdivision.dtos.*;
import com.eventtix.user.RoleRepository;
import com.eventtix.user.UserRepository;
import com.eventtix.user.UserService;
import com.eventtix.user.dtos.RegisterUserRequest;
import com.eventtix.user.entities.Role;
import com.eventtix.user.entities.RoleEnum;
import com.eventtix.user.entities.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.GeometryFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DbSeeder implements CommandLineRunner {
    private final LocationRepository locationRepository;
    private final LocationSectionSubdivisionService subdivisionService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserService userService;
    private final GeometryService geometryService;
    private final LocationSectionSubdivisionRepository locationSectionSubdivisionRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            log.info("Database has already been initialized");
            return;
        }

        log.info("Initializing database with seed data...");

        List<User> users = createUsers();
        var adminUser = users.stream()
                .filter(u->u.getRole().getName().toString().equals(RoleEnum.ADMIN.toString()))
                .findFirst()
                .orElse(null);
        if (adminUser == null) {
            throw new RuntimeException("Admin user was not created successfully");
        }

        createLocationWithSubdivisions(users.stream().map(User::getId).toList());

        log.info("Database has been initialized");
    }

    private List<User> createUsers() {
        log.info("Creating users...");

        var adminRole = roleRepository.findByName(RoleEnum.ADMIN).orElseGet(() -> {
            Role role = new Role();
            role.setName(RoleEnum.ADMIN);
            return roleRepository.save(role);
        });
        var userRole = roleRepository.findByName(RoleEnum.USER).orElseGet(() -> {
            Role role = new Role();
            role.setName(RoleEnum.USER);
            return roleRepository.save(role);
        });

        RegisterUserRequest registerAdminRequest = new RegisterUserRequest();
        registerAdminRequest.setEmail("admin@eventtix.com");
        registerAdminRequest.setPassword("Admin123!");
        registerAdminRequest.setUsername("admin");
        registerAdminRequest.setConfirmPassword("Admin123!");

        RegisterUserRequest registerUserRequest = new RegisterUserRequest();
        registerUserRequest.setPassword("User123!");
        registerUserRequest.setUsername("user");
        registerUserRequest.setEmail("user@eventtix.com");
        registerUserRequest.setConfirmPassword("User123!");

        var requests = List.of(registerAdminRequest, registerUserRequest);
        var users = new ArrayList<User>();

        for (var request : requests) {
            var res = userService.registerUser(request, "");
            users.add(res.getUser());
        }

        var adminUser = users.getFirst();
        if (adminUser == null) {
            throw new RuntimeException("Admin user was not created successfully");
        }
        adminUser.setRole(adminRole);
        userRepository.save(adminUser);
        return users;
    }

    private void createLocationWithSubdivisions(List<Integer> creatorsIds) {
        log.info("Creating location with subdivisions and seats...");

        Location location = new Location();
        location.setName("Silesian Stadium");
        location.setCity("Chorzów");
        location.setAddress("ul. Katowicka 10");
        location.setPostalCode("41-500");
        location.setLocation(geometryService.createPoint(18.975, 50.296));
        LocationManager locationManager = LocationManager.builder()
                .location(location)
                .user(userRepository.findById(creatorsIds.getFirst()).orElseThrow())
                .build();
        location.addLocationManager(locationManager);
        location = locationRepository.save(location);

        CreateLocationSectionSubdivisionRequest concertLayoutReq = new CreateLocationSectionSubdivisionRequest();
        concertLayoutReq.setLocationId(location.getId());
        concertLayoutReq.setName("Concert Layout (Main Stage)");
        concertLayoutReq.setGridDefinition(new GridDefinitionDto(50, 50));

        CreateStandingSectionRequest goldenCircleReq = new CreateStandingSectionRequest();
        goldenCircleReq.setName("Golden Circle - Standing Area");
        goldenCircleReq.setMaxCapacity(2000);
        var goldenCircleCells = generateGridCellDtos(0, 4, 0, 9);
        goldenCircleCells.add(new GridCellDto(6, 2));
        goldenCircleCells.add(new GridCellDto(6, 3));
        goldenCircleReq.setGridCells(goldenCircleCells);

        CreateSeatedSectionRequest concertStandsReq = new CreateSeatedSectionRequest();
        concertStandsReq.setName("Premium Stands");
        concertStandsReq.setGridCells(generateGridCellDtos(10, 19, 20, 24));
        concertStandsReq.setGridDefinition(new GridDefinitionDto(10, 5));

        concertStandsReq.setSeatRequests(generateSeats(10, 5));

        concertLayoutReq.setStandingSectionRequests(List.of(goldenCircleReq));
        concertLayoutReq.setSeatedSectionRequests(List.of(concertStandsReq));

        subdivisionService.createLocationSectionSubdivision(concertLayoutReq, creatorsIds.getFirst());

        CreateLocationSectionSubdivisionRequest matchLayoutReq = new CreateLocationSectionSubdivisionRequest();
        matchLayoutReq.setLocationId(location.getId());
        matchLayoutReq.setName("Match Layout (Football)");
        matchLayoutReq.setGridDefinition(new GridDefinitionDto(100, 100));

        CreateStandingSectionRequest ultrasSectionReq = new CreateStandingSectionRequest();
        ultrasSectionReq.setName("Ultras Section (Standing)");
        ultrasSectionReq.setMaxCapacity(5000);
        ultrasSectionReq.setGridCells(generateGridCellDtos(40, 59, 0, 9));

        CreateSeatedSectionRequest familyStandsReq = new CreateSeatedSectionRequest();
        familyStandsReq.setName("Family Sector");
        familyStandsReq.setGridCells(generateGridCellDtos(20, 34, 40, 54));
        familyStandsReq.setGridDefinition(new GridDefinitionDto(15, 15));
        familyStandsReq.setSeatRequests(generateSeats(15, 15));

        matchLayoutReq.setStandingSectionRequests(List.of(ultrasSectionReq));
        matchLayoutReq.setSeatedSectionRequests(List.of(familyStandsReq));

        subdivisionService.createLocationSectionSubdivision(matchLayoutReq, creatorsIds.get(1));
    }

    private List<GridCellDto> generateGridCellDtos(int startX, int endX, int startY, int endY) {
        List<GridCellDto> cells = new ArrayList<>();
        for (int x = startX; x <= endX; x++) {
            for (int y = startY; y <= endY; y++) {
                cells.add(new GridCellDto(x, y));
            }
        }
        return cells;
    }

    private List<CreateSeatRequest> generateSeats(int gridWidth, int gridHeight) {
        List<CreateSeatRequest> seats = new ArrayList<>();
        for (int x = 0; x < gridWidth; x++) {
            for (int y = 0; y < gridHeight; y++) {
                CreateSeatRequest seat = new CreateSeatRequest();
                seat.setCoordinateX(x);
                seat.setCoordinateY(y);

                // Here we rely purely on automatic seat number generation
                seat.setSeatNumber(null);

                seats.add(seat);
            }
        }
        return seats;
    }
}
