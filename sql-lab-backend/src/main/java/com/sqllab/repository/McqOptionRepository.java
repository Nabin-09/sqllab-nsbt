package com.sqllab.repository;

import com.sqllab.entity.McqOption;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface McqOptionRepository extends JpaRepository<McqOption, Long> {
    List<McqOption> findByQuestion_QuestionId(Long questionId);
}
