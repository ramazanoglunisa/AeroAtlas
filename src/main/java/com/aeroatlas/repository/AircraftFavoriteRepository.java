
package com.aeroatlas.repository;

import com.aeroatlas.entity.AircraftFavorite;
import com.aeroatlas.entity.AircraftFavoriteId;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AircraftFavoriteRepository
        extends JpaRepository<AircraftFavorite, AircraftFavoriteId> {

    @EntityGraph(attributePaths = {
            "aircraft",
            "aircraft.manufacturer",
            "aircraft.category"
    })
    List<AircraftFavorite> findByUser_UserIdOrderByCreatedAtDesc(
            Integer userId
    );

    boolean existsByUser_UserIdAndAircraft_AircraftId(
            Integer userId,
            Integer aircraftId
    );

    void deleteByUser_UserIdAndAircraft_AircraftId(
            Integer userId,
            Integer aircraftId
    );
}
