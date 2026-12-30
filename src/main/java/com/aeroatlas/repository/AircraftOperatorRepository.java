
package com.aeroatlas.repository;

import com.aeroatlas.entity.AircraftOperator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AircraftOperatorRepository extends JpaRepository<AircraftOperator, Integer> {

    List<AircraftOperator> findByAircraft_AircraftId(Integer aircraftId);

}
