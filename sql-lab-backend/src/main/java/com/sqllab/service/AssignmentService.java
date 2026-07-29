package com.sqllab.service;

import com.sqllab.dto.*;
import com.sqllab.entity.*;
import com.sqllab.exception.AppException;
import com.sqllab.repository.*;
import com.sqllab.security.AuthContext;
import com.sqllab.service.evaluation.McqEvaluator;
import com.sqllab.service.evaluation.SqlEvaluator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final AssignmentQuestionRepository assignmentQuestionRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final AssignmentAnswerRepository answerRepository;
    private final BatchRepository batchRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final QuestionService questionService;
    private final SqlEvaluator sqlEvaluator;

    public AssignmentService(AssignmentRepository assignmentRepository,
                             AssignmentQuestionRepository assignmentQuestionRepository,
                             AssignmentSubmissionRepository submissionRepository,
                             AssignmentAnswerRepository answerRepository,
                             BatchRepository batchRepository,
                             QuestionRepository questionRepository,
                             UserRepository userRepository,
                             StudentProfileRepository studentProfileRepository,
                             QuestionService questionService,
                             SqlEvaluator sqlEvaluator) {
        this.assignmentRepository = assignmentRepository;
        this.assignmentQuestionRepository = assignmentQuestionRepository;
        this.submissionRepository = submissionRepository;
        this.answerRepository = answerRepository;
        this.batchRepository = batchRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.questionService = questionService;
        this.sqlEvaluator = sqlEvaluator;
    }

    @Transactional
    public AssignmentDto createAssignment(String title, Long batchId, LocalDateTime deadline,
                                          String instructions, String pdfPath, List<Long> questionIds) {
        AuthContext.requireInstructor();
        Long userId = AuthContext.getCurrentUser().userId();
        AppUser instructor = userRepository.findById(userId).orElseThrow();

        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new AppException("Batch not found with id: " + batchId));

        Assignment assignment = new Assignment();
        assignment.setTitle(title);
        assignment.setBatch(batch);
        assignment.setDeadline(deadline);
        assignment.setInstructions(instructions);
        assignment.setPdfPath(pdfPath);
        assignment.setCreatedBy(instructor);

        Assignment savedAssignment = assignmentRepository.save(assignment);

        if (questionIds != null && !questionIds.isEmpty()) {
            int seq = 1;
            for (Long qId : questionIds) {
                Question question = questionRepository.findById(qId)
                        .orElseThrow(() -> new AppException("Question not found with id: " + qId));
                AssignmentQuestion aq = new AssignmentQuestion(savedAssignment, question, seq++);
                assignmentQuestionRepository.save(aq);
            }
        }

        return getAssignmentById(savedAssignment.getAssignmentId());
    }

    @Transactional(readOnly = true)
    public List<AssignmentDto> getAssignmentsForBatch(Long batchId) {
        Long currentUserId = AuthContext.getCurrentUser().userId();
        return assignmentRepository.findByBatch_BatchId(batchId).stream().map(a -> {
            AssignmentDto dto = mapToDto(a, false);
            submissionRepository.findByAssignment_AssignmentIdAndStudent_UserId(a.getAssignmentId(), currentUserId)
                    .ifPresent(sub -> {
                        dto.setIsSubmitted(true);
                        dto.setSubmission(mapSubmissionToDto(sub));
                    });
            return dto;
        }).toList();
    }

    @Transactional(readOnly = true)
    public AssignmentDto getAssignmentById(Long assignmentId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new AppException("Assignment not found with id: " + assignmentId));
        return mapToDto(assignment, true);
    }

    @Transactional
    public SubmissionDto submitAssignment(Long assignmentId, SubmitAnswersRequest request) {
        AuthContext.requireStudent();
        Long studentId = AuthContext.getCurrentUser().userId();
        AppUser student = userRepository.findById(studentId).orElseThrow();

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new AppException("Assignment not found with id: " + assignmentId));

        // Enforce Deadline Check
        if (LocalDateTime.now().isAfter(assignment.getDeadline())) {
            throw new AppException("Assignment deadline has passed. Submissions are closed.");
        }

        Optional<AssignmentSubmission> existing = submissionRepository.findByAssignment_AssignmentIdAndStudent_UserId(assignmentId, studentId);
        if (existing.isPresent()) {
            throw new AppException("You have already submitted this assignment.");
        }

        AssignmentSubmission submission = new AssignmentSubmission();
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setSubmittedAt(LocalDateTime.now());
        submission.setPdfPath(request.getPdfPath());

        AssignmentSubmission savedSubmission = submissionRepository.save(submission);

        List<AssignmentQuestion> aqList = assignmentQuestionRepository.findByAssignment_AssignmentIdOrderBySeqNoAsc(assignmentId);
        Map<Long, Question> questionMap = new HashMap<>();
        for (AssignmentQuestion aq : aqList) {
            questionMap.put(aq.getQuestion().getQuestionId(), aq.getQuestion());
        }

        BigDecimal totalScore = BigDecimal.ZERO;
        List<AssignmentAnswer> answersToSave = new ArrayList<>();

        if (request.getAnswers() != null) {
            for (SubmitAnswersRequest.AnswerSubmissionItem item : request.getAnswers()) {
                Question question = questionMap.get(item.getQuestionId());
                if (question == null) continue;

                AssignmentAnswer answer = new AssignmentAnswer();
                answer.setSubmission(savedSubmission);
                answer.setQuestion(question);

                BigDecimal itemScore = BigDecimal.ZERO;

                if (question.getQuestionType() == QuestionType.MCQ) {
                    if (item.getMcqOptionId() != null) {
                        McqOption option = question.getOptions().stream()
                                .filter(o -> o.getOptionId().equals(item.getMcqOptionId()))
                                .findFirst().orElse(null);
                        answer.setMcqOption(option);
                        itemScore = McqEvaluator.evaluate(item.getMcqOptionId(), question.getOptions(), question.getMarks());
                    }
                } else if (question.getQuestionType() == QuestionType.SQL_QUERY) {
                    answer.setStudentQuery(item.getStudentQuery());
                    if (item.getStudentQuery() != null && !item.getStudentQuery().isBlank()) {
                        DemoTableSet demoSet = question.getDemoTableSet();
                        SqlEvaluator.EvaluationResult res = sqlEvaluator.evaluate(
                                demoSet != null ? demoSet.getDemoSetId() : null,
                                demoSet != null ? demoSet.getDdlScript() : null,
                                demoSet != null ? demoSet.getSeedScript() : null,
                                question.getCorrectQuery(),
                                item.getStudentQuery(),
                                question.getMarks(),
                                Boolean.TRUE.equals(question.getOrderSensitive())
                        );
                        itemScore = res.score();
                    }
                }

                answer.setAutoScore(itemScore);
                answer.setScore(itemScore);
                totalScore = totalScore.add(itemScore);
                answersToSave.add(answer);
            }
        }

        answerRepository.saveAll(answersToSave);
        savedSubmission.setTotalScore(totalScore);
        submissionRepository.save(savedSubmission);

        return mapSubmissionToDto(savedSubmission);
    }

    @Transactional(readOnly = true)
    public List<SubmissionDto> getAssignmentSubmissions(Long assignmentId) {
        AuthContext.requireInstructor();
        return submissionRepository.findByAssignment_AssignmentId(assignmentId).stream()
                .map(this::mapSubmissionToDto)
                .toList();
    }

    @Transactional
    public SubmissionDto overrideAnswerScore(Long answerId, ScoreOverrideRequest request) {
        AuthContext.requireInstructor();
        Long instructorId = AuthContext.getCurrentUser().userId();
        AppUser instructor = userRepository.findById(instructorId).orElseThrow();

        AssignmentAnswer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new AppException("Answer not found with id: " + answerId));

        answer.setScore(request.getNewScore());
        answer.setOverrideBy(instructor);
        answer.setOverrideReason(request.getReason());
        answer.setOverriddenAt(LocalDateTime.now());
        answerRepository.save(answer);

        // Recalculate total submission score
        AssignmentSubmission submission = answer.getSubmission();
        submission.setEvaluationStatus(EvaluationStatus.MANUAL_OVERRIDE);
        List<AssignmentAnswer> allAnswers = answerRepository.findBySubmission_SubmissionId(submission.getSubmissionId());
        BigDecimal total = allAnswers.stream()
                .map(a -> a.getScore() != null ? a.getScore() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        submission.setTotalScore(total);
        submissionRepository.save(submission);

        return mapSubmissionToDto(submission);
    }

    private AssignmentDto mapToDto(Assignment a, boolean includeQuestions) {
        AssignmentDto dto = new AssignmentDto();
        dto.setAssignmentId(a.getAssignmentId());
        dto.setTitle(a.getTitle());
        if (a.getBatch() != null) {
            dto.setBatchId(a.getBatch().getBatchId());
            dto.setBatchName(a.getBatch().getBatchName());
        }
        dto.setDeadline(a.getDeadline());
        dto.setInstructions(a.getInstructions());
        dto.setPdfPath(a.getPdfPath());
        dto.setCreatedAt(a.getCreatedAt());

        if (includeQuestions) {
            List<AssignmentQuestion> aqList = assignmentQuestionRepository.findByAssignment_AssignmentIdOrderBySeqNoAsc(a.getAssignmentId());
            dto.setQuestions(aqList.stream().map(aq -> questionService.mapToQuestionDto(aq.getQuestion())).toList());
        }
        return dto;
    }

    private SubmissionDto mapSubmissionToDto(AssignmentSubmission sub) {
        SubmissionDto dto = new SubmissionDto();
        dto.setSubmissionId(sub.getSubmissionId());
        dto.setTargetId(sub.getAssignment().getAssignmentId());
        dto.setStudentId(sub.getStudent().getUserId());
        dto.setStudentName(sub.getStudent().getName());
        dto.setStudentEmail(sub.getStudent().getEmail());
        dto.setSubmittedAt(sub.getSubmittedAt());
        dto.setIsAutoSubmitted(sub.getIsAutoSubmitted());
        dto.setPdfPath(sub.getPdfPath());
        dto.setTotalScore(sub.getTotalScore());
        dto.setEvaluationStatus(sub.getEvaluationStatus());

        studentProfileRepository.findById(sub.getStudent().getUserId())
                .ifPresent(sp -> dto.setRollNo(sp.getRollNo()));

        List<AssignmentAnswer> answers = answerRepository.findBySubmission_SubmissionId(sub.getSubmissionId());
        dto.setAnswers(answers.stream().map(a -> {
            AnswerItemDto item = new AnswerItemDto();
            item.setAnswerId(a.getAnswerId());
            item.setQuestionId(a.getQuestion().getQuestionId());
            item.setQuestionTitle(a.getQuestion().getTitle());
            item.setMaxMarks(a.getQuestion().getMarks());
            item.setStudentQuery(a.getStudentQuery());
            item.setScore(a.getScore());
            item.setAutoScore(a.getAutoScore());
            if (a.getMcqOption() != null) {
                item.setMcqOptionId(a.getMcqOption().getOptionId());
                item.setMcqOptionText(a.getMcqOption().getOptionText());
            }
            if (a.getOverrideBy() != null) {
                item.setOverrideByName(a.getOverrideBy().getName());
                item.setOverrideReason(a.getOverrideReason());
                item.setOverriddenAt(a.getOverriddenAt());
            }
            return item;
        }).toList());

        return dto;
    }
}
