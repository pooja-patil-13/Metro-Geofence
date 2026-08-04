package com.metro.geofence.service;

import com.metro.geofence.config.StationProperties;
import com.metro.geofence.dto.GeofenceResponse;
import com.metro.geofence.dto.LocationRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Service
public class GeofenceService {

    private static final double EARTH_RADIUS_METERS = 6_371_000;

    private final StationProperties stationProperties;

    private final Map<String, Boolean> currentlyInsideMap = new ConcurrentHashMap<>();

    @Autowired
    public GeofenceService(StationProperties stationProperties) {
        this.stationProperties = stationProperties;
    }


    public GeofenceResponse processLocationUpdate(LocationRequest request) {
        List<GeofenceResponse.StationStatus> statuses = new ArrayList<>();
        List<String> events = new ArrayList<>();

        for (StationProperties.Station station : stationProperties.getStations()) {
            double distance = haversineDistance(
                    station.getLatitude(), station.getLongitude(),
                    request.getLatitude(), request.getLongitude()
            );

            boolean isInsideNow = distance <= station.getRadiusMeters();
            String stateKey = request.getDeviceId() + "|" + station.getName();
            boolean wasInside = currentlyInsideMap.getOrDefault(stateKey, false);

            if (isInsideNow && !wasInside) {

                events.add(String.format(stationProperties.getMessages().getEnter(), station.getName()));
            } else if (!isInsideNow && wasInside) {

                events.add(stationProperties.getMessages().getExit());
            }

            currentlyInsideMap.put(stateKey, isInsideNow);
            statuses.add(new GeofenceResponse.StationStatus(station.getName(), isInsideNow, distance));
        }

        return new GeofenceResponse(request.getDeviceId(), statuses, events);
    }


    private double haversineDistance(double lat1, double lon1, double lat2, double lon2) {
        double phi1 = Math.toRadians(lat1);
        double phi2 = Math.toRadians(lat2);
        double deltaPhi = Math.toRadians(lat2 - lat1);
        double deltaLambda = Math.toRadians(lon2 - lon1);

        double a = Math.sin(deltaPhi / 2) * Math.sin(deltaPhi / 2)
                + Math.cos(phi1) * Math.cos(phi2)
                * Math.sin(deltaLambda / 2) * Math.sin(deltaLambda / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_METERS * c;
    }
}
