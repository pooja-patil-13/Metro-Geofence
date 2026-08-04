# Metro Station Geofencing (Spring Boot)

A configurable geofencing service. Detects when a device (passenger phone /
staff ticketing machine) enters or exits a circular zone around a metro
station, and returns a welcome/goodbye message.

## Run it

```bash
mvn spring-boot:run
```

Server starts on `http://localhost:8080`.

Note: `pom.xml` is just Maven's build/dependency descriptor. All the actual
**Spring configuration is annotation-based** -- `@SpringBootApplication`,
`@ConfigurationProperties`, `@Service`, `@RestController`. There's no
`applicationContext.xml` or XML bean wiring anywhere in this project.

## Configure a station

Edit `src/main/resources/application.yml` -- **nothing else needs to change**:

```yaml
metro:
  stations:
    - name: Swargate Metro
      latitude: 18.5018
      longitude: 73.8612
      radiusMeters: 100
```

Change `name`, `latitude`, `longitude`, or `radiusMeters` freely, or add more
stations as extra list entries -- the same code automatically handles all of
them.

## Test it

Send a location update as if a device is standing at the station:

```bash
curl -X POST http://localhost:8080/api/location \
  -H "Content-Type: application/json" \
  -d '{
        "deviceId": "device-123",
        "latitude": 18.5018,
        "longitude": 73.8612
      }'
```

Response (first call -- device just entered):

```json
{
  "deviceId": "device-123",
  "stationStatuses": [
    { "stationName": "Swargate Metro", "inside": true, "distanceMeters": 0.0 }
  ],
  "events": [ "Welcome to Swargate Metro Station" ]
}
```

Now send an update far away from the station:

```bash
curl -X POST http://localhost:8080/api/location \
  -H "Content-Type: application/json" \
  -d '{
        "deviceId": "device-123",
        "latitude": 18.5300,
        "longitude": 73.9000
      }'
```

Response (device just left):

```json
{
  "deviceId": "device-123",
  "stationStatuses": [
    { "stationName": "Swargate Metro", "inside": false, "distanceMeters": 3421.7 }
  ],
  "events": [ "Hope you had a wonderful journey" ]
}
```

Calling it again with the same "far away" coordinates produces an empty
`events` list -- the message only fires once, on the actual transition, not
on every request.

## How it works

- `StationProperties` binds `metro.*` from `application.yml` into Java objects.
- `GeofenceService` calculates the distance between the device and each
  configured station using the Haversine formula, and keeps per-device,
  per-station state (`inside` / `outside`) in memory so it can detect
  enter/exit *transitions* rather than firing the message on every call.
- `LocationController` exposes `POST /api/location` for the mobile app or
  ticketing device to call on every GPS fix (e.g. every 5-10 seconds).

## Notes for production use

- In-memory state (`ConcurrentHashMap`) resets if the app restarts, and won't
  work if you scale to multiple instances behind a load balancer. For that,
  move `currentlyInsideMap` into Redis or a DB table keyed by
  `(device_id, station_name)`.
- You may want to persist enter/exit events (e.g. to trigger ticket
  validation, attendance logging, etc.) rather than just returning them in
  the response -- that would go in `GeofenceService`, right where the
  transition is detected.
