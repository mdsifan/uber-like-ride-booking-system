package com.rideshare.rideservice.dto;

import com.rideshare.rideservice.model.RideStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

public class RideResponse {

    private UUID id;
    private String riderId;
    private String driverId;
    private double pickUpLatitude;
    private double pickUpLongitude;
    private String pickUpAddress;
    private double dropLatitude;
    private double dropLongitude;
    private String dropAddress;
    private RideStatus status;
    private double estimatedFare;
    private double actualFare;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

}
