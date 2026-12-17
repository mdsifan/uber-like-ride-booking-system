package com.rideshare.rideservice.service.impl;


import com.rideshare.rideservice.dto.RideRequest;
import com.rideshare.rideservice.dto.RideResponse;
import com.rideshare.rideservice.event.RideRequestedEvent;
import com.rideshare.rideservice.model.Ride;
import com.rideshare.rideservice.model.RideStatus;
import com.rideshare.rideservice.repository.RideRepository;
import com.rideshare.rideservice.service.RideService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RideServiceImpl implements RideService {

    private final RideRepository rideRepository;
    private final ModelMapper modelMapper;
    private final KafkaTemplate<String, RideRequestedEvent> kafkaTemplate;

    private static final String RIDE_REQUESTED_TOPIC = "ride.requested";

    @Override
    public @Nullable RideResponse getRideDetails(UUID rideId) {
        log.info("In RideServiceImpl Fetching ride details for rideID : {}", rideId);
        return rideRepository.findById(rideId)
                .map(ride -> modelMapper.map(ride, RideResponse.class))
                .orElseThrow(() -> new RuntimeException("Ride not found with id: " + rideId));

    }

    @Override
    public @Nullable RideResponse requestRide(RideRequest rideRequest) {
        log.info("In RideServiceImpl creating a new ride request for riderId: {}", rideRequest.getRiderId());

        // Creating ride entity from request

        Ride ride = new Ride();

        ride.setRiderId(rideRequest.getRiderId());
        ride.setPickUpLatitude(rideRequest.getPickUpLatitude());
        ride.setPickUpLongitude(rideRequest.getPickUpLongitude());
        ride.setPickUpAddress(rideRequest.getPickUpAddress());
        ride.setDropLatitude(rideRequest.getDropLatitude());
        ride.setDropLongitude(rideRequest.getDropLongitude());
        ride.setDropAddress(rideRequest.getDropAddress());
        ride.setStatus(RideStatus.REQUESTED);
        ride.setEstimatedFare(calculateEstimateFare(rideRequest));

        //saving ride entity into the db
        Ride savedRide = rideRepository.save(ride);


        //creating event to publish to kafka
        RideRequestedEvent rideRequestedEvent = new RideRequestedEvent()
                .builder()
                .rideId(savedRide.getId())
                .riderId(savedRide.getRiderId())
                .pickUpLatitude(savedRide.getPickUpLatitude())
                .pickUpLongitude(savedRide.getPickUpLongitude())
                .pickUpAddress(savedRide.getPickUpAddress())
                .dropLatitude(savedRide.getDropLatitude())
                .dropLongitude(savedRide.getDropLongitude())
                .dropAddress(savedRide.getDropAddress()).build();

        kafkaTemplate.send(RIDE_REQUESTED_TOPIC, savedRide.getId().toString(), rideRequestedEvent);

        log.info("Ride requested event sent to Kafka for rideId: {}", savedRide.getId());


        //changing the status becuase matching service will consume the event and again saving the entity
        savedRide.setStatus(RideStatus.MATCHING);
        rideRepository.save(savedRide);

        return modelMapper.map(savedRide, RideResponse.class);

    }


    private double calculateEstimateFare(RideRequest request) {

        // Step 1: Convert latitude and longitude from degrees to radians

        double lat1 = Math.toRadians(request.getPickUpLatitude());
        double lat2 = Math.toRadians(request.getDropLatitude());

        double lon1 = Math.toRadians(request.getPickUpLongitude());
        double lon2 = Math.toRadians(request.getDropLongitude());

        // Step 2: Calculate differences

        double dLat = lat2 - lat1;
        double dLon = lon2 - lon1;

        // Step 3: Calculate intermediate value 'a'

        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.pow(Math.sin(dLon / 2), 2);

        // Step 4: Calculate angular distance

        double c = 2 * Math.asin(Math.sqrt(a));

        // Step 5: Calculate distance in kilometers

        double distanceInKm = 6371 * c;

        // Step 6: Calculate estimated fare

        double baseFare = 50;
        double ratePerKm = 12;

        double fare = baseFare + (distanceInKm * ratePerKm);

        // Round to 2 decimal places

        return Math.round(fare * 100.0) / 100.0;
    }

    @Override
    public void updateRideWithDriver(UUID rideId, String driverId) {

        log.info("Driver accepted so updating the status and assigning the driver to the ride with rideId :{}" + rideId);

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new RuntimeException("Ride not found with id: " + rideId));

        ride.setDriverId(driverId);
        ride.setStatus(RideStatus.ACCEPTED);

        rideRepository.save(ride);

    }

    @Override
    public @Nullable List<RideResponse> getRidesByRider(String riderId) {

        return rideRepository.findByRiderIdOrderByCreatedAtDesc(riderId).stream()
                .map(ride -> modelMapper.map(ride, RideResponse.class))
                .toList();
    }

    @Override
    public @Nullable RideResponse startRide(UUID rideId) {
        Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not found with id: " + rideId));

        if (ride.getStatus() != RideStatus.ACCEPTED) {
            throw new RuntimeException("Ride is not in ACCEPTED status, cannot start the ride as it is in " + ride.getStatus());
        }

        ride.setStatus(RideStatus.RIDE_STARTED);
        ride.setStartedAt(LocalDateTime.now());
        rideRepository.save(ride);

        return modelMapper.map(ride, RideResponse.class);
    }

    @Override
    public @Nullable RideResponse completeRide(UUID rideId) {
        Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not found with id: " + rideId));

        if (ride.getStatus() != RideStatus.RIDE_STARTED) {
            throw new RuntimeException("Ride is not in RIDE_STARTED status, cannot complete the ride as it is in " + ride.getStatus());
        }

        ride.setStatus(RideStatus.COMPLETED);
        ride.setCompletedAt(LocalDateTime.now());
        ride.setActualFare(ride.getEstimatedFare());
        rideRepository.save(ride);

        return modelMapper.map(ride, RideResponse.class);
    }

    @Override
    public @Nullable RideResponse cancelRide(UUID rideId) {
        Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not found with id: " + rideId));
        ride.setStatus(RideStatus.CANCELLED);
        rideRepository.save(ride);
        return modelMapper.map(ride, RideResponse.class);
    }


}
