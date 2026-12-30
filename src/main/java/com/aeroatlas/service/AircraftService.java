
package com.aeroatlas.service;

import com.aeroatlas.entity.Aircraft;
import com.aeroatlas.repository.AircraftRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AircraftService {

    private final AircraftRepository repository;

    public AircraftService(AircraftRepository repository) {
        this.repository = repository;
    }

    public List<Aircraft> getAllAircraft() {
        return repository.findAll();
    }

    public Optional<Aircraft> getAircraftById(Integer id) {
        return repository.findById(id);
    }

    @Transactional
    public Aircraft saveAircraft(Aircraft aircraft) {

        if (aircraft.getManufacturer() == null
                || aircraft.getManufacturer().getManufacturerId() == null) {
            throw new IllegalArgumentException(
                    "Lütfen bir uçak üreticisi seçin."
            );
        }

        if (aircraft.getModelName() == null
                || aircraft.getModelName().isBlank()) {
            throw new IllegalArgumentException(
                    "Uçak model adı boş bırakılamaz."
            );
        }

        aircraft.setModelName(aircraft.getModelName().trim());

        Integer manufacturerId =
                aircraft.getManufacturer().getManufacturerId();

        boolean duplicate;

        if (aircraft.getAircraftId() == null) {
            duplicate =
                    repository
                            .existsByManufacturer_ManufacturerIdAndModelNameIgnoreCase(
                                    manufacturerId,
                                    aircraft.getModelName()
                            );
        } else {
            duplicate =
                    repository
                            .existsByManufacturer_ManufacturerIdAndModelNameIgnoreCaseAndAircraftIdNot(
                                    manufacturerId,
                                    aircraft.getModelName(),
                                    aircraft.getAircraftId()
                            );
        }

        if (duplicate) {
            throw new IllegalArgumentException(
                    "Bu üreticiye ait aynı uçak modeli zaten kayıtlı."
            );
        }

        return repository.save(aircraft);
    }

    public void deleteAircraft(Integer id) {
        repository.deleteById(id);
    }
}
