package com.sqllab.repository;

import com.sqllab.entity.Question;
import com.sqllab.entity.QuestionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    @Query("SELECT q FROM Question q WHERE (:qType IS NULL OR q.questionType = :qType) AND (:tag IS NULL OR q.tags LIKE %:tag%)")
    Page<Question> findQuestionsFilter(@Param("qType") QuestionType qType, @Param("tag") String tag, Pageable pageable);
}
