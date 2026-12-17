package com.rideshare.rideservice.service;

import com.rideshare.rideservice.dto.RideRequest;
import com.rideshare.rideservice.dto.RideResponse;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public interface RideService {
    @Nullable RideResponse getRideDetails(UUID rideId);

    @Nullable RideResponse requestRide(@Valid RideRequest rideRequest);

    void updateRideWithDriver(UUID rideId, String driverId);

    @Nullable List<RideResponse> getRidesByRider(String riderId);

    @Nullable RideResponse startRide(UUID rideId);

    @Nullable RideResponse completeRide(UUID rideId);

    @Nullable RideResponse cancelRide(UUID rideId);
}
