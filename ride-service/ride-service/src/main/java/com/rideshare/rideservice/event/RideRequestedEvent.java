package com.rideshare.rideservice.event;

/*
Event published to kafka when a ride is requested.
Matching service will consume this event.
TOPIC: ride.requested
 */


import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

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
