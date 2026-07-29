package com.sqllab.service;

import com.sqllab.dto.DemoTableSetDto;
import com.sqllab.dto.McqOptionDto;
import com.sqllab.dto.QuestionDto;
import com.sqllab.entity.*;
import com.sqllab.exception.AppException;
import com.sqllab.repository.DemoTableSetRepository;
import com.sqllab.repository.QuestionRepository;
import com.sqllab.repository.UserRepository;
import com.sqllab.security.AuthContext;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final DemoTableSetRepository demoTableSetRepository;
    private final UserRepository userRepository;

    public QuestionService(QuestionRepository questionRepository,
                           DemoTableSetRepository demoTableSetRepository,
                           UserRepository userRepository) {
        this.questionRepository = questionRepository;
        this.demoTableSetRepository = demoTableSetRepository;
        this.userRepository = userRepository;
    }

    // DEMO TABLE SETS
    @Transactional
    public DemoTableSetDto createDemoTableSet(String setName, String ddlScript, String seedScript) {
        AuthContext.requireInstructor();
        Long userId = AuthContext.getCurrentUser().userId();
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found"));

        DemoTableSet set = new DemoTableSet(setName, ddlScript, seedScript, user);
        DemoTableSet saved = demoTableSetRepository.save(set);
        return mapToDemoDto(saved);
    }

    @Transactional(readOnly = true)
    public List<DemoTableSetDto> getAllDemoTableSets() {
        return demoTableSetRepository.findAll().stream()
                .map(this::mapToDemoDto)
                .toList();
    }

    // QUESTIONS
    @Transactional
    @CacheEvict(value = "questions", allEntries = true)
    public QuestionDto createQuestion(QuestionDto dto) {
        AuthContext.requireInstructor();
        Long userId = AuthContext.getCurrentUser().userId();
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found"));

        Question question = new Question();
        question.setQuestionType(dto.getQuestionType());
        question.setTitle(dto.getTitle());
        question.setDescription(dto.getDescription());
        question.setCorrectQuery(dto.getCorrectQuery());
        question.setOrderSensitive(Boolean.TRUE.equals(dto.getOrderSensitive()));
        question.setMarks(dto.getMarks());
        question.setDifficulty(dto.getDifficulty());
        question.setTags(dto.getTags());
        question.setCreatedBy(user);

        if (dto.getQuestionType() == QuestionType.SQL_QUERY && dto.getDemoSetId() != null) {
            DemoTableSet demoSet = demoTableSetRepository.findById(dto.getDemoSetId())
                    .orElseThrow(() -> new AppException("Demo Table Set not found with id: " + dto.getDemoSetId()));
            question.setDemoTableSet(demoSet);
        }

        if (dto.getQuestionType() == QuestionType.MCQ && dto.getOptions() != null) {
            List<McqOption> options = new ArrayList<>();
            for (McqOptionDto optDto : dto.getOptions()) {
                options.add(new McqOption(question, optDto.getOptionText(), Boolean.TRUE.equals(optDto.getIsCorrect())));
            }
            question.setOptions(options);
        }

        Question saved = questionRepository.save(question);
        return mapToQuestionDto(saved);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "questions", key = "#qType + '-' + #tag + '-' + #page + '-' + #size")
    public Page<QuestionDto> getQuestionsFilter(QuestionType qType, String tag, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("questionId").descending());
        return questionRepository.findQuestionsFilter(qType, tag, pageRequest)
                .map(this::mapToQuestionDto);
    }

    @Transactional(readOnly = true)
    public QuestionDto getQuestionById(Long questionId) {
        Question q = questionRepository.findById(questionId)
                .orElseThrow(() -> new AppException("Question not found with id: " + questionId));
        return mapToQuestionDto(q);
    }

    @Transactional
    @CacheEvict(value = "questions", allEntries = true)
    public void deleteQuestion(Long questionId) {
        AuthContext.requireInstructor();
        questionRepository.deleteById(questionId);
    }

    private DemoTableSetDto mapToDemoDto(DemoTableSet set) {
        DemoTableSetDto dto = new DemoTableSetDto();
        dto.setDemoSetId(set.getDemoSetId());
        dto.setSetName(set.getSetName());
        dto.setDdlScript(set.getDdlScript());
        dto.setSeedScript(set.getSeedScript());
        dto.setCreatedAt(set.getCreatedAt());
        return dto;
    }

    public QuestionDto mapToQuestionDto(Question q) {
        QuestionDto dto = new QuestionDto();
        dto.setQuestionId(q.getQuestionId());
        dto.setQuestionType(q.getQuestionType());
        dto.setTitle(q.getTitle());
        dto.setDescription(q.getDescription());
        dto.setCorrectQuery(q.getCorrectQuery());
        dto.setOrderSensitive(q.getOrderSensitive());
        dto.setMarks(q.getMarks());
        dto.setDifficulty(q.getDifficulty());
        dto.setTags(q.getTags());
        dto.setCreatedAt(q.getCreatedAt());

        if (q.getDemoTableSet() != null) {
            dto.setDemoSetId(q.getDemoTableSet().getDemoSetId());
            dto.setDemoSetName(q.getDemoTableSet().getSetName());
            dto.setDdlScript(q.getDemoTableSet().getDdlScript());
            dto.setSeedScript(q.getDemoTableSet().getSeedScript());
        }

        if (q.getQuestionType() == QuestionType.MCQ && q.getOptions() != null) {
            List<McqOptionDto> optDtos = q.getOptions().stream().map(opt -> {
                McqOptionDto oDto = new McqOptionDto();
                oDto.setOptionId(opt.getOptionId());
                oDto.setOptionText(opt.getOptionText());
                oDto.setIsCorrect(opt.getIsCorrect());
                return oDto;
            }).toList();
            dto.setOptions(optDtos);
        }
        return dto;
    }
}
