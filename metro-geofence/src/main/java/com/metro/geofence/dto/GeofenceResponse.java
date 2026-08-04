package com.metro.geofence.dto;

import java.util.List;


public class GeofenceResponse {

    private String deviceId;
    private List<StationStatus> stationStatuses;
    private List<String> events;

    public GeofenceResponse() {
    }

    public GeofenceResponse(String deviceId, List<StationStatus> stationStatuses, List<String> events) {
        this.deviceId = deviceId;
        this.stationStatuses = stationStatuses;
        this.events = events;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public List<StationStatus> getStationStatuses() {
        return stationStatuses;
    }

    public void setStationStatuses(List<StationStatus> stationStatuses) {
        this.stationStatuses = stationStatuses;
    }

    public List<String> getEvents() {
        return events;
    }

    public void setEvents(List<String> events) {
        this.events = events;
    }


    public static class StationStatus {
        private String stationName;
        private boolean inside;
        private double distanceMeters;

        public StationStatus() {
        }

        public StationStatus(String stationName, boolean inside, double distanceMeters) {
            this.stationName = stationName;
            this.inside = inside;
            this.distanceMeters = distanceMeters;
        }

        public String getStationName() {
            return stationName;
        }

        public void setStationName(String stationName) {
            this.stationName = stationName;
        }

        public boolean isInside() {
            return inside;
        }

        public void setInside(boolean inside) {
            this.inside = inside;
        }

        public double getDistanceMeters() {
            return distanceMeters;
        }

        public void setDistanceMeters(double distanceMeters) {
            this.distanceMeters = distanceMeters;
        }
    }
}
