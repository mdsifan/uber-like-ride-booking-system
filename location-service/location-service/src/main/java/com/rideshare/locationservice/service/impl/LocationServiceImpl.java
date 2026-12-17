package com.rideshare.locationservice.service.impl;

import com.rideshare.locationservice.dto.DriverLocationRequest;
import com.rideshare.locationservice.dto.NearByDriverResponse;
import com.rideshare.locationservice.service.LocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {


    private static final String DRIVERS_GEO_KEY="driver_locations";

    private final RedisTemplate<String, String> redisTemplate;

    @Override
    public void updateDriverLocation(DriverLocationRequest driverLocationRequest) {
        log.info("Updating driver location for driver ID:{}", driverLocationRequest.getDriverId());

        // Implementation to update driver location in Redis
        Point point = new Point(driverLocationRequest.getLongitude(), driverLocationRequest.getLatitude());
        redisTemplate.opsForGeo().add(
                DRIVERS_GEO_KEY,
                point,
                driverLocationRequest.getDriverId()
        );

        log.info("Driver location updated successfully for driver ID:{}", driverLocationRequest.getDriverId());

    }

    @Override
    public @Nullable List<NearByDriverResponse> findNearByDrivers
            (double latitude, double longitude, double radiusInKm) {

        log.info("finding nearby drivers for latitude :{}, longitude :{} and radius :{}",
                latitude, longitude, radiusInKm);

        Circle searchArea = new Circle(new Point(longitude, latitude),
                new Distance(radiusInKm, Metrics.KILOMETERS));

        GeoResults<RedisGeoCommands.GeoLocation<String>> results = redisTemplate.opsForGeo()
                .radius(DRIVERS_GEO_KEY,
                        searchArea,
                        RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
                                .includeDistance()
                                .includeCoordinates()
                                .sortAscending()
                                .limit(10));

        if (results == null) {
            log.info("No nearby drivers found for latitude :{}, longitude :{}" +
                    " and radius :{}", latitude, longitude, radiusInKm);
            return null;
        }

        log.info("Found {} nearby drivers for latitude :{},longitude :{} and radius :{}", results.getContent().size(), latitude, longitude, radiusInKm);

        return results.getContent()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private NearByDriverResponse mapToResponse(
            GeoResult<RedisGeoCommands.GeoLocation<String>> result) {

        RedisGeoCommands.GeoLocation<String> location =
                result.getContent();

        Point point = location.getPoint();

        return new NearByDriverResponse(
                location.getName(),
                point.getY(),
                point.getX(),
                result.getDistance().getValue()
        );
    }

    @Override
    public void removeDriver(String driverId) {
        log.info("Removing driver with ID:{}", driverId);
        redisTemplate.opsForGeo().remove(DRIVERS_GEO_KEY, driverId);
        log.info("Driver removed successfully with ID:{}", driverId);
    }
}
