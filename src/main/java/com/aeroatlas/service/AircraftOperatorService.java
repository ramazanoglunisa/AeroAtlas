package com.aeroatlas.service;

import com.aeroatlas.entity.AircraftOperator;
import com.aeroatlas.repository.AircraftOperatorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AircraftOperatorService {

    private final AircraftOperatorRepository repository;

    public AircraftOperatorService(AircraftOperatorRepository repository) {
        this.repository = repository;
    }

    public List<AircraftOperator> getAllAircraftOperators() {
        return repository.findAll();
    }

    public Optional<AircraftOperator> getAircraftOperatorById(Integer id) {
        return repository.findById(id);
    }

    public AircraftOperator saveAircraftOperator(AircraftOperator aircraftOperator) {
        return repository.save(aircraftOperator);
    }

    public void deleteAircraftOperator(Integer id) {
        repository.deleteById(id);
    }
}