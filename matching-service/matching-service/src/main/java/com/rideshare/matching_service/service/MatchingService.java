package com.rideshare.matching_service.service;


import com.rideshare.matching_service.client.LocationServiceClient;
import com.rideshare.matching_service.dto.NearByDriverResponse;
import com.rideshare.matching_service.event.RideMatchedEvent;
import com.rideshare.matching_service.event.RideRequestedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class MatchingService {
    private final LocationServiceClient locationServiceClient;
    private final KafkaTemplate<String, RideMatchedEvent> kafkaTemplate;

    private static final String RIDE_MATCHED_TOPIC = "ride.matched";
    private static final double DEFAULT_SEARCH_RADIUS_KM = 5.0;

    /*
    Main matching algorithm is called when ride.requested is consumed from Kafka
    @param event

    STEPS:
    1. Ask location service for nearby drivers
    2. Score each driver and pick the best one
     */

    public void matchDriverForRide(RideRequestedEvent event) {

        // STEP 1
        List<NearByDriverResponse> nearByDrivers = locationServiceClient.getNearByDrivers(
                event.getPickUpLatitude(),
                event.getPickUpLongitude(),
                DEFAULT_SEARCH_RADIUS_KM);

        if (nearByDrivers.isEmpty()) {
            log.warn("No nearby drivers found for ride : {}", event.getRideId());
            return;
        }

        //STEP 2

        Optional<NearByDriverResponse> bestDriver = findBestDriver(nearByDrivers);

        if (bestDriver.isEmpty()) {
            log.warn("Could not find suitable driver for the ride : {}", event.getRideId());
            return;
        }

        NearByDriverResponse assignedDriver = bestDriver.get();


        //STEP 3 - Publish ride matched event to Kafka
        RideMatchedEvent matchedEvent = RideMatchedEvent.builder()
                .rideId(event.getRideId())
                .riderId(event.getRiderId())
                .driverId(assignedDriver.getDriverId())
                .driverLatitude(assignedDriver.getLatitude())
                .driverLongitude(assignedDriver.getLongitude())
                .distanceToPickupKm(assignedDriver.getDistanceInKm())
                .build();

        kafkaTemplate.send(RIDE_MATCHED_TOPIC, event.getRideId().toString(), matchedEvent);

        log.info("Ride matched event published successfully");

    }

    /*

    Driver scoring algorithm
    70% weightage of distance and 30 % weightage on rating
    distance is inversly proportional to score(because more priority is given to the nearest driver)
    so formula
    score = (1/distance)*distanceweightage + (rating * ratingWeightage)
     */

    private Optional<NearByDriverResponse> findBestDriver(List<NearByDriverResponse> nearByDrivers) {

        double distanceWeightage = 0.7;
        double ratingWieightage = 0.3;

        return nearByDrivers.stream()
                .max(Comparator.comparingDouble(driver -> {
                            double distanceScore = (1 / driver.getDistanceInKm() + 0.1);
                            double randomRating = 4.0 + Math.random();//between 4 - 5

                            return ((distanceScore * distanceWeightage) + (randomRating * ratingWieightage));
                        }
                ));

    }

}
