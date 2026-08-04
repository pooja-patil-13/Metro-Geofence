package com.metro.geofence;

import com.metro.geofence.config.StationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(StationProperties.class)
public class GeofenceApplication {

    public static void main(String[] args) {
        SpringApplication.run(GeofenceApplication.class, args);
    }
}
