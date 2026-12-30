
package com.aeroatlas.controller;

import com.aeroatlas.entity.OperationLog;
import com.aeroatlas.service.OperationLogService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/logs")
public class OperationLogController {

    private final OperationLogService service;

    public OperationLogController(OperationLogService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<OperationLog>> getAll() {
        return ResponseEntity.ok(service.getAllLogs());
    }
}
