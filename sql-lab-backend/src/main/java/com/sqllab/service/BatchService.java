package com.sqllab.service;

import com.sqllab.dto.BatchDto;
import com.sqllab.entity.AppUser;
import com.sqllab.entity.Batch;
import com.sqllab.exception.AppException;
import com.sqllab.repository.BatchRepository;
import com.sqllab.repository.UserRepository;
import com.sqllab.security.AuthContext;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BatchService {

    private final BatchRepository batchRepository;
    private final UserRepository userRepository;

    public BatchService(BatchRepository batchRepository, UserRepository userRepository) {
        this.batchRepository = batchRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    @CacheEvict(value = "batches", allEntries = true)
    public BatchDto createBatch(String batchName) {
        AuthContext.requireInstructor();
        Long currentUserId = AuthContext.getCurrentUser().userId();
        AppUser instructor = userRepository.findById(currentUserId)
                .orElseThrow(() -> new AppException("Instructor user not found"));

        Batch batch = new Batch(batchName, instructor);
        Batch saved = batchRepository.save(batch);

        return mapToDto(saved);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "batches")
    public List<BatchDto> getAllBatches() {
        return batchRepository.findAll().stream()
                .map(this::mapToDto)
                .toList();
    }

    @Transactional
    @CacheEvict(value = "batches", allEntries = true)
    public BatchDto updateBatch(Long batchId, String batchName) {
        AuthContext.requireInstructor();
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new AppException("Batch not found with id: " + batchId));
        
        batch.setBatchName(batchName);
        Batch updated = batchRepository.save(batch);
        return mapToDto(updated);
    }

    private BatchDto mapToDto(Batch b) {
        BatchDto dto = new BatchDto();
        dto.setBatchId(b.getBatchId());
        dto.setBatchName(b.getBatchName());
        if (b.getCreatedBy() != null) {
            dto.setCreatedById(b.getCreatedBy().getUserId());
            dto.setCreatedByName(b.getCreatedBy().getName());
        }
        dto.setCreatedAt(b.getCreatedAt());
        return dto;
    }
}
