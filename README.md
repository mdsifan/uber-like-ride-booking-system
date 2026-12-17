&#x20;**Uber Like Ride Booking System**



A backend project inspired by Uber, built using Java and Spring Boot.



The goal is to build a ride-booking system where riders can request rides and find nearby drivers. I'm using this project to learn microservices, Kafka, Redis and backend system design.



**Tech Stack**



\- Java 21

\- Spring Boot

\- Apache Kafka

\- Redis

\- MySQL

\- Docker

\- Maven



**Services**



\### Location Service

\- Handles driver location updates.

\- Uses Redis Geospatial to find nearby drivers.



\### Ride Service

\- Handles ride requests.

\- Stores ride information in MySQL.

\- Publishes and consumes Kafka events.



\### Matching Service

\- Finds nearby drivers for ride requests.

\- Communicates with Location Service.

\- Uses Kafka to communicate with Ride Service.



\## How it works



1\. Rider requests a ride.

2\. Ride Service saves the request and publishes an event to Kafka.

3\. Matching Service consumes the event and looks for nearby drivers.

4\. Location Service uses Redis to find nearby drivers.

5\. Matching Service selects a driver and publishes another Kafka event.

6\. Ride Service consumes the event and updates the ride.



\## Running Locally



\*\*Prerequisites\*\*

\- Java 21

\- Docker Desktop

\- IntelliJ IDEA



Start the required infrastructure:



docker compose up -d





Run each Spring Boot service from IntelliJ.



&#x20;Service ->  Port 

&#x20;Location Service -> 8082

&#x20;Ride Service -> 8083

&#x20;Matching Service -> 8084



Configure the required environment variables before starting the services.



\## Future Implementation



\- JWT authentication and authorization.



Built as a learning project.

