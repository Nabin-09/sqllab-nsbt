package com.sqllab.repository;

import com.sqllab.entity.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssessmentRepository extends JpaRepository<Assessment, Long> {
    List<Assessment> findByBatch_BatchId(Long batchId);
}
