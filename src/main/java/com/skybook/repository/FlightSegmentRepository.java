package com.skybook.repository;

import com.skybook.entity.Flight;
import com.skybook.entity.FlightSegment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FlightSegmentRepository extends JpaRepository<FlightSegment, Long> {
    List<FlightSegment> findByFlightOrderBySequenceAsc(Flight flight);
}
