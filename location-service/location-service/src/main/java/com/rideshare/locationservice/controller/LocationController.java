package com.rideshare.locationservice.controller;

import com.rideshare.locationservice.dto.DriverLocationRequest;
import com.rideshare.locationservice.dto.NearByDriverResponse;
import com.rideshare.locationservice.service.LocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
@Slf4j
public class LocationController {

    private final LocationService locationService;

    //driver's phone call this every 3 seconds to update the drivers location
    @PostMapping("/drivers/update")
    public ResponseEntity<String> updateDriverLocation
    (@RequestBody DriverLocationRequest driverLocationRequest) {
        locationService.updateDriverLocation(driverLocationRequest);
        return ResponseEntity.ok("Driver location updated successfully");
    }

    //get nearby drivers based on the given latitude,longitude and radius
    //It is called by matching service when ride is requested
    @GetMapping("/drivers/nearby")
    public ResponseEntity<List<NearByDriverResponse>> getNearByDrivers
    (@RequestParam double latitude,
     @RequestParam double longitude,
     @RequestParam(defaultValue = "5.0") double radiusInKm) {
        return ResponseEntity.ok(locationService.findNearByDrivers(latitude, longitude, radiusInKm));
    }


    //remove driver when driver goes offline
    @DeleteMapping("/drivers/{driverId}")
    public ResponseEntity<String>removeDriver(@PathVariable String driverId){
        locationService.removeDriver(driverId);
        return ResponseEntity.ok("Driver removed successfully");
    }

}
