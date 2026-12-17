package com.rideshare.matching_service.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/*
Event published to kafka topic ride.matched
so that ride-service can consume to update ride with assigned driver
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RideMatchedEvent {

    private UUID rideId;
    private String riderId;
    private String driverId;
    private double driverLatitude;
    private double driverLongitude;
    private double distanceToPickupKm;

}
