package com.sqllab.repository;

import com.sqllab.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {
    
    @Query("SELECT s FROM StudentProfile s JOIN FETCH s.user u LEFT JOIN FETCH s.batch b WHERE (:batchId IS NULL OR b.batchId = :batchId)")
    List<StudentProfile> findStudentsByBatchId(@Param("batchId") Long batchId);
}
