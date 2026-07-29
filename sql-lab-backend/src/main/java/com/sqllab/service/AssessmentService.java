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
public class AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final AssessmentQuestionRepository assessmentQuestionRepository;
    private final AssessmentSubmissionRepository submissionRepository;
    private final AssessmentAnswerRepository answerRepository;
    private final BatchRepository batchRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final QuestionService questionService;
    private final SqlEvaluator sqlEvaluator;

    public AssessmentService(AssessmentRepository assessmentRepository,
                             AssessmentQuestionRepository assessmentQuestionRepository,
                             AssessmentSubmissionRepository submissionRepository,
                             AssessmentAnswerRepository answerRepository,
                             BatchRepository batchRepository,
                             QuestionRepository questionRepository,
                             UserRepository userRepository,
                             StudentProfileRepository studentProfileRepository,
                             QuestionService questionService,
                             SqlEvaluator sqlEvaluator) {
        this.assessmentRepository = assessmentRepository;
        this.assessmentQuestionRepository = assessmentQuestionRepository;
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
    public AssessmentDto createAssessment(String title, Long batchId, LocalDateTime startTime,
                                          LocalDateTime endTime, List<Long> questionIds) {
        AuthContext.requireInstructor();
        Long userId = AuthContext.getCurrentUser().userId();
        AppUser instructor = userRepository.findById(userId).orElseThrow();

        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new AppException("Batch not found with id: " + batchId));

        if (endTime.isBefore(startTime)) {
            throw new AppException("End time cannot be before start time.");
        }

        Assessment assessment = new Assessment();
        assessment.setTitle(title);
        assessment.setBatch(batch);
        assessment.setStartTime(startTime);
        assessment.setEndTime(endTime);
        assessment.setCreatedBy(instructor);

        Assessment savedAssessment = assessmentRepository.save(assessment);

        if (questionIds != null && !questionIds.isEmpty()) {
            int seq = 1;
            for (Long qId : questionIds) {
                Question question = questionRepository.findById(qId)
                        .orElseThrow(() -> new AppException("Question not found with id: " + qId));
                AssessmentQuestion aq = new AssessmentQuestion(savedAssessment, question, seq++);
                assessmentQuestionRepository.save(aq);
            }
        }

        return getAssessmentById(savedAssessment.getAssessmentId());
    }

    @Transactional(readOnly = true)
    public List<AssessmentDto> getAssessmentsForBatch(Long batchId) {
        Long currentUserId = AuthContext.getCurrentUser().userId();
        LocalDateTime now = LocalDateTime.now();

        return assessmentRepository.findByBatch_BatchId(batchId).stream().map(a -> {
            AssessmentDto dto = mapToDto(a, false);
            if (now.isBefore(a.getStartTime())) {
                dto.setStatus("UPCOMING");
            } else if (now.isAfter(a.getEndTime())) {
                dto.setStatus("ENDED");
            } else {
                dto.setStatus("ACTIVE");
            }

            submissionRepository.findByAssessment_AssessmentIdAndStudent_UserId(a.getAssessmentId(), currentUserId)
                    .ifPresent(sub -> {
                        dto.setIsStarted(sub.getStartedAt() != null);
                        dto.setIsSubmitted(sub.getSubmittedAt() != null);
                        dto.setSubmission(mapSubmissionToDto(sub));
                    });
            return dto;
        }).toList();
    }

    @Transactional
    public AssessmentDto startAssessment(Long assessmentId) {
        AuthContext.requireStudent();
        Long studentId = AuthContext.getCurrentUser().userId();
        AppUser student = userRepository.findById(studentId).orElseThrow();

        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new AppException("Assessment not found with id: " + assessmentId));

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(assessment.getStartTime())) {
            throw new AppException("Assessment has not started yet.");
        }
        if (now.isAfter(assessment.getEndTime())) {
            throw new AppException("Assessment time window has closed.");
        }

        AssessmentSubmission submission = submissionRepository
                .findByAssessment_AssessmentIdAndStudent_UserId(assessmentId, studentId)
                .orElseGet(() -> {
                    AssessmentSubmission sub = new AssessmentSubmission();
                    sub.setAssessment(assessment);
                    sub.setStudent(student);
                    sub.setStartedAt(now);
                    return submissionRepository.save(sub);
                });

        if (submission.getSubmittedAt() != null) {
            throw new AppException("You have already submitted this assessment.");
        }

        AssessmentDto dto = mapToDto(assessment, true);
        dto.setStatus("ACTIVE");
        dto.setIsStarted(true);
        dto.setSubmission(mapSubmissionToDto(submission));
        return dto;
    }

    @Transactional(readOnly = true)
    public AssessmentDto getAssessmentById(Long assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new AppException("Assessment not found with id: " + assessmentId));
        return mapToDto(assessment, true);
    }

    @Transactional
    public SubmissionDto submitAssessment(Long assessmentId, SubmitAnswersRequest request, boolean isAutoSubmit) {
        Long studentId = AuthContext.getCurrentUser().userId();
        AppUser student = userRepository.findById(studentId).orElseThrow();

        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new AppException("Assessment not found with id: " + assessmentId));

        AssessmentSubmission submission = submissionRepository
                .findByAssessment_AssessmentIdAndStudent_UserId(assessmentId, studentId)
                .orElseThrow(() -> new AppException("You have not started this assessment attempt."));

        if (submission.getSubmittedAt() != null) {
            return mapSubmissionToDto(submission); // Already submitted
        }

        submission.setSubmittedAt(LocalDateTime.now());
        submission.setIsAutoSubmitted(isAutoSubmit || LocalDateTime.now().isAfter(assessment.getEndTime()));

        List<AssessmentQuestion> aqList = assessmentQuestionRepository.findByAssessment_AssessmentIdOrderBySeqNoAsc(assessmentId);
        Map<Long, Question> questionMap = new HashMap<>();
        for (AssessmentQuestion aq : aqList) {
            questionMap.put(aq.getQuestion().getQuestionId(), aq.getQuestion());
        }

        BigDecimal totalScore = BigDecimal.ZERO;
        List<AssessmentAnswer> answersToSave = new ArrayList<>();

        if (request != null && request.getAnswers() != null) {
            for (SubmitAnswersRequest.AnswerSubmissionItem item : request.getAnswers()) {
                Question question = questionMap.get(item.getQuestionId());
                if (question == null) continue;

                AssessmentAnswer answer = new AssessmentAnswer();
                answer.setSubmission(submission);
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
        submission.setTotalScore(totalScore);
        submissionRepository.save(submission);

        return mapSubmissionToDto(submission);
    }

    @Transactional(readOnly = true)
    public List<SubmissionDto> getAssessmentSubmissions(Long assessmentId) {
        AuthContext.requireInstructor();
        return submissionRepository.findByAssessment_AssessmentId(assessmentId).stream()
                .map(this::mapSubmissionToDto)
                .toList();
    }

    @Transactional
    public SubmissionDto overrideAnswerScore(Long answerId, ScoreOverrideRequest request) {
        AuthContext.requireInstructor();
        Long instructorId = AuthContext.getCurrentUser().userId();
        AppUser instructor = userRepository.findById(instructorId).orElseThrow();

        AssessmentAnswer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new AppException("Answer not found with id: " + answerId));

        answer.setScore(request.getNewScore());
        answer.setOverrideBy(instructor);
        answer.setOverrideReason(request.getReason());
        answer.setOverriddenAt(LocalDateTime.now());
        answerRepository.save(answer);

        AssessmentSubmission submission = answer.getSubmission();
        submission.setEvaluationStatus(EvaluationStatus.MANUAL_OVERRIDE);
        List<AssessmentAnswer> allAnswers = answerRepository.findBySubmission_SubmissionId(submission.getSubmissionId());
        BigDecimal total = allAnswers.stream()
                .map(a -> a.getScore() != null ? a.getScore() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        submission.setTotalScore(total);
        submissionRepository.save(submission);

        return mapSubmissionToDto(submission);
    }

    private AssessmentDto mapToDto(Assessment a, boolean includeQuestions) {
        AssessmentDto dto = new AssessmentDto();
        dto.setAssessmentId(a.getAssessmentId());
        dto.setTitle(a.getTitle());
        if (a.getBatch() != null) {
            dto.setBatchId(a.getBatch().getBatchId());
            dto.setBatchName(a.getBatch().getBatchName());
        }
        dto.setStartTime(a.getStartTime());
        dto.setEndTime(a.getEndTime());
        dto.setCreatedAt(a.getCreatedAt());

        if (includeQuestions) {
            List<AssessmentQuestion> aqList = assessmentQuestionRepository.findByAssessment_AssessmentIdOrderBySeqNoAsc(a.getAssessmentId());
            dto.setQuestions(aqList.stream().map(aq -> questionService.mapToQuestionDto(aq.getQuestion())).toList());
        }
        return dto;
    }

    private SubmissionDto mapSubmissionToDto(AssessmentSubmission sub) {
        SubmissionDto dto = new SubmissionDto();
        dto.setSubmissionId(sub.getSubmissionId());
        dto.setTargetId(sub.getAssessment().getAssessmentId());
        dto.setStudentId(sub.getStudent().getUserId());
        dto.setStudentName(sub.getStudent().getName());
        dto.setStudentEmail(sub.getStudent().getEmail());
        dto.setStartedAt(sub.getStartedAt());
        dto.setSubmittedAt(sub.getSubmittedAt());
        dto.setIsAutoSubmitted(sub.getIsAutoSubmitted());
        dto.setTotalScore(sub.getTotalScore());
        dto.setEvaluationStatus(sub.getEvaluationStatus());

        studentProfileRepository.findById(sub.getStudent().getUserId())
                .ifPresent(sp -> dto.setRollNo(sp.getRollNo()));

        List<AssessmentAnswer> answers = answerRepository.findBySubmission_SubmissionId(sub.getSubmissionId());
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
