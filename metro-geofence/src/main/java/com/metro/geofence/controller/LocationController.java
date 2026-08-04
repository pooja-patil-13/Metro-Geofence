package com.metro.geofence.controller;

import com.metro.geofence.dto.GeofenceResponse;
import com.metro.geofence.dto.LocationRequest;
import com.metro.geofence.service.GeofenceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/location")
public class LocationController {

    private final GeofenceService geofenceService;

    @Autowired
    public LocationController(GeofenceService geofenceService) {
        this.geofenceService = geofenceService;
    }

    @PostMapping
    public GeofenceResponse updateLocation(@Valid @RequestBody LocationRequest request) {
        return geofenceService.processLocationUpdate(request);
    }
}
