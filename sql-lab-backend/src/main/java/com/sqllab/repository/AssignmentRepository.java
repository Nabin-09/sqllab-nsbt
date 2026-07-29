package com.sqllab.repository;

import com.sqllab.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByBatch_BatchId(Long batchId);
}
