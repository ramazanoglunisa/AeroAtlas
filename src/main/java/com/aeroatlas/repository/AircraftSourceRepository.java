
package com.aeroatlas.repository;

import com.aeroatlas.entity.AircraftSource;
import com.aeroatlas.entity.AircraftSourceId;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AircraftSourceRepository
        extends JpaRepository<AircraftSource, AircraftSourceId> {

    @EntityGraph(attributePaths = "source")
    List<AircraftSource> findByAircraft_AircraftIdOrderBySource_SourceId(
            Integer aircraftId
    );
}
