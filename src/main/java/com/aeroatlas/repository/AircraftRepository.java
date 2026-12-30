
package com.aeroatlas.repository;

import com.aeroatlas.entity.Aircraft;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AircraftRepository extends JpaRepository<Aircraft, Integer> {

    boolean existsByManufacturer_ManufacturerIdAndModelNameIgnoreCase(
            Integer manufacturerId,
            String modelName
    );

    boolean existsByManufacturer_ManufacturerIdAndModelNameIgnoreCaseAndAircraftIdNot(
            Integer manufacturerId,
            String modelName,
            Integer aircraftId
    );
}
