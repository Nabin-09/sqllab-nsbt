package com.sqllab.repository;

import com.sqllab.entity.DemoTableSet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DemoTableSetRepository extends JpaRepository<DemoTableSet, Long> {
}
