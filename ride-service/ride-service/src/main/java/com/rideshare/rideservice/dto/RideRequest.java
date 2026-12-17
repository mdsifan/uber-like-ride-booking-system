package com.rideshare.rideservice.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RideRequest {

    @NotBlank(message = "Rider ID is required")
    private String riderId;

    @NotNull(message = "Pick UP latitude is required")
    private double pickUpLatitude;

    @NotNull(message = "PickUp Longitude is required")
    private double pickUpLongitude;

    @NotNull(message = "PickUp Address is required")
    private String pickUpAddress;

    @NotNull(message = "Drop Latitude is required")
    private double dropLatitude;

    @NotNull(message = "Drop Longitude is required")
    private double dropLongitude;

    @NotNull(message = "Drop Address is required")
    private String dropAddress;

}
