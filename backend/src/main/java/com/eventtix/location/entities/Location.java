package com.eventtix.location.entities;

import com.eventtix.locationSectionSubdivision.dtos.LocationListSubdivsionInfoDto;
import com.eventtix.event.entities.Event;
import com.eventtix.locationSectionSubdivision.entities.LocationSectionSubdivision;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.locationtech.jts.geom.Point;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "location")
@ToString
public class Location {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private UUID id;

    @Column(name = "name", nullable = false, length = Integer.MAX_VALUE)
    private String name;

    @Column(name = "city")
    private String city;

    @Column(name = "address")
    private String address;

    @Column(name = "postal_code")
    private String postalCode;

    @Column(name="coords", columnDefinition = "geography(Point,4326)")
    private Point location;

    @OneToMany(mappedBy = "location")
    @ToString.Exclude
    private Set<Event> events = new LinkedHashSet<>();

    @OneToMany(mappedBy = "location", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    @ToString.Exclude
    private Set<LocationManager> locationManagers = new LinkedHashSet<>();

    @OneToMany(mappedBy = "location", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    @OrderBy("id asc")
    @ToString.Exclude
    private Set<LocationSectionSubdivision> locationSectionSubdivisions = new LinkedHashSet<>();

    public Integer getSubdivisionsMaxCapacity() {
        return getLocationSectionSubdivisions()
                .stream()
                .map(LocationSectionSubdivision::getMaxCapacity)
                .max(Integer::compareTo).orElse(0);
    }

    public List<LocationListSubdivsionInfoDto> getLocationSectionSubdivisionInfos() {
        return getLocationSectionSubdivisions()
                .stream()
                .map(LocationSectionSubdivision::toLocationListSubdivisionInfoDto)
                .toList();
    }

    public void addLocationManager(LocationManager locationManager) {
        this.locationManagers.add(locationManager);
        locationManager.setLocation(this);
    }

    public void removeLocationManager(LocationManager locationManager) {
        this.locationManagers.remove(locationManager);
        locationManager.setLocation(null);
    }

    public void addLocationSectionSubdivision(LocationSectionSubdivision locationSectionSubdivision) {
        this.locationSectionSubdivisions.add(locationSectionSubdivision);
        locationSectionSubdivision.setLocation(this);
    }

    public void removeLocationSectionSubdivision(LocationSectionSubdivision locationSectionSubdivision) {
        this.locationSectionSubdivisions.remove(locationSectionSubdivision);
        locationSectionSubdivision.setLocation(null);
    }
}