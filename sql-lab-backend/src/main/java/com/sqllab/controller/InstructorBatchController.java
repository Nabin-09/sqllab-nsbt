package com.sqllab.controller;

import com.sqllab.dto.BatchDto;
import com.sqllab.service.BatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/instructor/batches")
public class InstructorBatchController {

    private final BatchService batchService;

    public InstructorBatchController(BatchService batchService) {
        this.batchService = batchService;
    }

    @PostMapping
    public ResponseEntity<BatchDto> createBatch(@RequestBody Map<String, String> payload) {
        return ResponseEntity.ok(batchService.createBatch(payload.get("batchName")));
    }

    @GetMapping
    public ResponseEntity<List<BatchDto>> getAllBatches() {
        return ResponseEntity.ok(batchService.getAllBatches());
    }

    @PutMapping("/{id}")
    public ResponseEntity<BatchDto> updateBatch(@PathVariable("id") Long batchId,
                                                @RequestBody Map<String, String> payload) {
        return ResponseEntity.ok(batchService.updateBatch(batchId, payload.get("batchName")));
    }
}
