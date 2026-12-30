package com.aeroatlas.service;

import com.aeroatlas.entity.Operator;
import com.aeroatlas.repository.OperatorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OperatorService {

    private final OperatorRepository repository;

    public OperatorService(OperatorRepository repository) {
        this.repository = repository;
    }

    public List<Operator> getAllOperators() {
        return repository.findAll();
    }

    public Optional<Operator> getOperatorById(Integer id) {
        return repository.findById(id);
    }

    public Operator saveOperator(Operator operator) {
        return repository.save(operator);
    }

    public void deleteOperator(Integer id) {
        repository.deleteById(id);
    }
}