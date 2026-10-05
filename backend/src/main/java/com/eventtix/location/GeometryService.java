package com.eventtix.location;

import com.eventtix.location.entities.Location;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;

@RequiredArgsConstructor
public class GeometryService {
    private final GeometryFactory geometryFactory;

    public Point createPoint(double longitude, double latitude) {
        return geometryFactory.createPoint(new Coordinate(longitude, latitude));
    }

    public double calculateDistanceInKm(Point p1, Point p2) {
        if (p1 == null || p2 == null) {
            return 0;
        }

        double lat1 = p1.getY();
        double lon1 = p1.getX();
        double lat2 = p2.getY();
        double lon2 = p2.getX();

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double earthRadiusKm = 6371.0;

        return c * earthRadiusKm;
    }

    public Double getDistanceBetweenTwoLocations(Double latitude, Double longitude, Point point) {
        if (latitude != null && longitude != null) {
            var userPoint = createPoint(longitude, latitude);
            if (userPoint != null) {
                return calculateDistanceInKm(userPoint, point);
            }
        }
        return null;
    }
}
