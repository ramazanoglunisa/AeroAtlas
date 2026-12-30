package com.aeroatlas.service;

import com.aeroatlas.entity.OperationLog;
import com.aeroatlas.repository.OperationLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperationLogService {

    private final OperationLogRepository repository;

    public OperationLogService(OperationLogRepository repository) {
        this.repository = repository;
    }

    public List<OperationLog> getAllLogs() {
        return repository.findAll();
    }

    public OperationLog saveLog(OperationLog log) {
        return repository.save(log);
    }
}