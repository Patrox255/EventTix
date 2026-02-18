package com.eventtix.specifications;

import com.eventtix.entities.Location;
import com.eventtix.services.GeometryService;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class LocationSpec {
    private final GeometryService geometryService;

    public Specification<Location> belongsToAGivenCity(String city) {
        return (root, query, criteriaBuilder) -> {
            if (city == null || city.isBlank()) {
                return null;
            }
            String pattern = "%" + city.toLowerCase() + "%";
            return criteriaBuilder.like(criteriaBuilder.lower(root.get("city")), pattern);
        };
    }
    public Specification<Location> isLocationWithinSpecificRadius(Double lat, Double lng, Double radiusInKm) {
        return (root, query, criteriaBuilder) -> {
            if (lat == null || lng == null || radiusInKm == null) {
                return null;
            }

            var locationPoint = geometryService.createPoint(lng, lat);
            var radiusInMeters = radiusInKm * 1000;

            return criteriaBuilder.lessThanOrEqualTo(
                    criteriaBuilder.function("ST_Distance", Double.class, root.get("location"), criteriaBuilder.literal(locationPoint)),
                    radiusInMeters
            );
        };
    }

    public Specification<Location> hasMinimumCapacity(Integer minCapacity) {
        return (root, query, criteriaBuilder) -> {
            if (minCapacity == null) {
                return null;
            }

            query.distinct(true);

            var subdivisionsJoin = root.join("locationSectionSubdivisions");

            return criteriaBuilder.greaterThanOrEqualTo(subdivisionsJoin.get("maxCapacity"), minCapacity);
        };
    }
}
