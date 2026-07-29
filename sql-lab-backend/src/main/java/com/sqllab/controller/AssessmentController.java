package com.sqllab.controller;

import com.sqllab.dto.*;
import com.sqllab.security.AuthContext;
import com.sqllab.service.AssessmentService;
import com.sqllab.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AssessmentController {

    private final AssessmentService assessmentService;
    private final AuthService authService;

    public AssessmentController(AssessmentService assessmentService, AuthService authService) {
        this.assessmentService = assessmentService;
        this.authService = authService;
    }

    // INSTRUCTOR ENDPOINTS
    @PostMapping("/instructor/assessments")
    public ResponseEntity<AssessmentDto> createAssessment(@RequestBody Map<String, Object> payload) {
        String title = (String) payload.get("title");
        Long batchId = Long.valueOf(payload.get("batchId").toString());
        LocalDateTime startTime = LocalDateTime.parse((String) payload.get("startTime"));
        LocalDateTime endTime = LocalDateTime.parse((String) payload.get("endTime"));

        @SuppressWarnings("unchecked")
        List<Integer> qIdsRaw = (List<Integer>) payload.get("questionIds");
        List<Long> questionIds = qIdsRaw != null ? qIdsRaw.stream().map(Long::valueOf).toList() : List.of();

        return ResponseEntity.ok(assessmentService.createAssessment(title, batchId, startTime, endTime, questionIds));
    }

    @GetMapping("/instructor/assessments/{id}/submissions")
    public ResponseEntity<List<SubmissionDto>> getSubmissions(@PathVariable("id") Long assessmentId) {
        return ResponseEntity.ok(assessmentService.getAssessmentSubmissions(assessmentId));
    }

    @PatchMapping("/instructor/assessments/answers/{answerId}/score")
    public ResponseEntity<SubmissionDto> overrideScore(@PathVariable("answerId") Long answerId,
                                                        @RequestBody ScoreOverrideRequest request) {
        return ResponseEntity.ok(assessmentService.overrideAnswerScore(answerId, request));
    }

    // STUDENT ENDPOINTS
    @GetMapping("/student/assessments")
    public ResponseEntity<List<AssessmentDto>> getStudentAssessments() {
        Long userId = AuthContext.getCurrentUser().userId();
        UserDto profile = authService.getUserProfile(userId);
        if (profile.getBatchId() == null) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(assessmentService.getAssessmentsForBatch(profile.getBatchId()));
    }

    @PostMapping("/student/assessments/{id}/start")
    public ResponseEntity<AssessmentDto> startAssessment(@PathVariable("id") Long assessmentId) {
        return ResponseEntity.ok(assessmentService.startAssessment(assessmentId));
    }

    @PostMapping("/student/assessments/{id}/submit")
    public ResponseEntity<SubmissionDto> submitAssessment(@PathVariable("id") Long assessmentId,
                                                           @RequestBody(required = false) SubmitAnswersRequest request) {
        return ResponseEntity.ok(assessmentService.submitAssessment(assessmentId, request, false));
    }
}
