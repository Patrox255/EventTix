package com.eventtix.location;

import com.eventtix.generic.SpecificationExpressionProvider;
import com.eventtix.location.dtos.CoordinatesDto;
import com.eventtix.location.entities.Location;
import jakarta.persistence.criteria.Path;
import lombok.AllArgsConstructor;
import org.locationtech.jts.geom.Point;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class LocationSpec {
    public static <T>Specification<T> isCoordinatesLocationWithinSpecificRadius(
            Point locationPoint,
            Double radiusInKm,
            SpecificationExpressionProvider<T> locationSpecificationExpressionProvider) {
        return (root, query, criteriaBuilder) -> {
            if (locationPoint == null || radiusInKm == null) {
                return null;
            }

            var radiusInMeters = radiusInKm * 1000;
            var locationExpr = locationSpecificationExpressionProvider.getExpression(root, query, criteriaBuilder);

            return criteriaBuilder.lessThanOrEqualTo(
                    criteriaBuilder.function("ST_Distance", Double.class, locationExpr, criteriaBuilder.literal(locationPoint)),
                    radiusInMeters
            );
        };
    }
    public static Specification<Location> belongsToAGivenCity(String city) {
        return (root, query, criteriaBuilder) -> {
            if (city == null || city.isBlank()) {
                return null;
            }
            String pattern = "%" + city.toLowerCase() + "%";
            return criteriaBuilder.like(criteriaBuilder.lower(root.get("city")), pattern);
        };
    }
    public static Specification<Location> isLocationWithinSpecificRadius(Point locationPoint, Double radiusInKm) {
        return isCoordinatesLocationWithinSpecificRadius(locationPoint, radiusInKm,
                (root, query, cb) -> root.get("location"));
    }

    public static Specification<Location> hasMinimumCapacity(Integer minCapacity) {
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
