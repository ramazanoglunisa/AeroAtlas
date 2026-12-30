package com.aeroatlas.service;

import com.aeroatlas.entity.Manufacturer;
import com.aeroatlas.repository.ManufacturerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ManufacturerService {

    private final ManufacturerRepository repository;

    public ManufacturerService(ManufacturerRepository repository) {
        this.repository = repository;
    }

    public List<Manufacturer> getAllManufacturers() {
        return repository.findAll();
    }

    public Optional<Manufacturer> getManufacturerById(Integer id) {
        return repository.findById(id);
    }

    public Manufacturer saveManufacturer(Manufacturer manufacturer) {
        return repository.save(manufacturer);
    }

    public void deleteManufacturer(Integer id) {
        repository.deleteById(id);
    }
}