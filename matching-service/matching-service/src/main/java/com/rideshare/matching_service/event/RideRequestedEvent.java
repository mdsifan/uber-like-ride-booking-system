package com.rideshare.matching_service.event;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;


/*
Event consumed from kafka topic ride.requested
Published by ride-service when a rider requests a ride
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RideRequestedEvent {
    private UUID rideId;
    private String riderId;

    //PICKUP
    private double pickUpLatitude;
    private double pickUpLongitude;
    private String pickUpAddress;

    //DROP
    private double dropLatitude;
    private double dropLongitude;
    private String dropAddress;
}
