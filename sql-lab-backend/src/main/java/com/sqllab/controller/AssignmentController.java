package com.sqllab.controller;

import com.sqllab.dto.*;
import com.sqllab.security.AuthContext;
import com.sqllab.service.AssignmentService;
import com.sqllab.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final AuthService authService;

    public AssignmentController(AssignmentService assignmentService, AuthService authService) {
        this.assignmentService = assignmentService;
        this.authService = authService;
    }

    // INSTRUCTOR ENDPOINTS
    @PostMapping("/instructor/assignments")
    public ResponseEntity<AssignmentDto> createAssignment(@RequestBody Map<String, Object> payload) {
        String title = (String) payload.get("title");
        Long batchId = Long.valueOf(payload.get("batchId").toString());
        LocalDateTime deadline = LocalDateTime.parse((String) payload.get("deadline"));
        String instructions = (String) payload.get("instructions");
        String pdfPath = (String) payload.get("pdfPath");

        @SuppressWarnings("unchecked")
        List<Integer> qIdsRaw = (List<Integer>) payload.get("questionIds");
        List<Long> questionIds = qIdsRaw != null ? qIdsRaw.stream().map(Long::valueOf).toList() : List.of();

        return ResponseEntity.ok(assignmentService.createAssignment(title, batchId, deadline, instructions, pdfPath, questionIds));
    }

    @GetMapping("/instructor/assignments/{id}/submissions")
    public ResponseEntity<List<SubmissionDto>> getSubmissions(@PathVariable("id") Long assignmentId) {
        return ResponseEntity.ok(assignmentService.getAssignmentSubmissions(assignmentId));
    }

    @PatchMapping("/instructor/assignments/answers/{answerId}/score")
    public ResponseEntity<SubmissionDto> overrideScore(@PathVariable("answerId") Long answerId,
                                                        @RequestBody ScoreOverrideRequest request) {
        return ResponseEntity.ok(assignmentService.overrideAnswerScore(answerId, request));
    }

    // STUDENT ENDPOINTS
    @GetMapping("/student/assignments")
    public ResponseEntity<List<AssignmentDto>> getStudentAssignments() {
        Long userId = AuthContext.getCurrentUser().userId();
        UserDto profile = authService.getUserProfile(userId);
        if (profile.getBatchId() == null) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(assignmentService.getAssignmentsForBatch(profile.getBatchId()));
    }

    @GetMapping("/student/assignments/{id}")
    public ResponseEntity<AssignmentDto> getAssignmentDetails(@PathVariable("id") Long assignmentId) {
        return ResponseEntity.ok(assignmentService.getAssignmentById(assignmentId));
    }

    @PostMapping("/student/assignments/{id}/submit")
    public ResponseEntity<SubmissionDto> submitAssignment(@PathVariable("id") Long assignmentId,
                                                           @RequestBody SubmitAnswersRequest request) {
        return ResponseEntity.ok(assignmentService.submitAssignment(assignmentId, request));
    }
}
