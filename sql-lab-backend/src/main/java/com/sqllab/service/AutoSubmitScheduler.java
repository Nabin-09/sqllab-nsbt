package com.sqllab.service;

import com.sqllab.entity.AssessmentSubmission;
import com.sqllab.repository.AssessmentSubmissionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class AutoSubmitScheduler {

    private static final Logger log = LoggerFactory.getLogger(AutoSubmitScheduler.class);

    private final AssessmentSubmissionRepository submissionRepository;
    private final AssessmentService assessmentService;

    public AutoSubmitScheduler(AssessmentSubmissionRepository submissionRepository,
                                AssessmentService assessmentService) {
        this.submissionRepository = submissionRepository;
        this.assessmentService = assessmentService;
    }

    @Scheduled(fixedRate = 15000)
    @Transactional
    public void autoSubmitExpiredAssessments() {
        LocalDateTime now = LocalDateTime.now();
        List<AssessmentSubmission> expiredSubmissions =
                submissionRepository.findBySubmittedAtIsNullAndAssessment_EndTimeBefore(now);

        if (!expiredSubmissions.isEmpty()) {
            log.info("AutoSubmitScheduler: Found {} unsubmitted assessment attempts past end_time.", expiredSubmissions.size());
            for (AssessmentSubmission sub : expiredSubmissions) {
                try {
                    // Force submit assessment with auto-submit flag
                    assessmentService.submitAssessment(sub.getAssessment().getAssessmentId(), null, true);
                    log.info("Auto-submitted assessment {} for student {}",
                            sub.getAssessment().getAssessmentId(), sub.getStudent().getUserId());
                } catch (Exception e) {
                    log.error("Failed to auto-submit assessment attempt {}: {}", sub.getSubmissionId(), e.getMessage());
                }
            }
        }
    }
}
