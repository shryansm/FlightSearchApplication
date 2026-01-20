package com.mmt.repository;

import com.mmt.model.Flight;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface FlightRepository extends MongoRepository<Flight, String> {

    List<Flight> findByFrom(String from);

    List<Flight> findByFlightNo(String flightNo);

    @Query("{ 'from': { $in: ?0 }, 'to': ?1 }")
    List<Flight> findByFromInAndTo(Set<String> fromAirports, String to);
}