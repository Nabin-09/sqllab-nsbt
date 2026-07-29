package com.sqllab.controller;

import com.sqllab.dto.DemoTableSetDto;
import com.sqllab.dto.QuestionDto;
import com.sqllab.entity.QuestionType;
import com.sqllab.service.QuestionService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/instructor")
public class QuestionBankController {

    private final QuestionService questionService;

    public QuestionBankController(QuestionService questionService) {
        this.questionService = questionService;
    }

    // Demo Tables
    @PostMapping("/demo-tables")
    public ResponseEntity<DemoTableSetDto> createDemoTableSet(@RequestBody Map<String, String> payload) {
        return ResponseEntity.ok(questionService.createDemoTableSet(
                payload.get("setName"),
                payload.get("ddlScript"),
                payload.get("seedScript")
        ));
    }

    @GetMapping("/demo-tables")
    public ResponseEntity<List<DemoTableSetDto>> getAllDemoTableSets() {
        return ResponseEntity.ok(questionService.getAllDemoTableSets());
    }

    // Questions
    @PostMapping("/questions")
    public ResponseEntity<QuestionDto> createQuestion(@RequestBody QuestionDto dto) {
        return ResponseEntity.ok(questionService.createQuestion(dto));
    }

    @GetMapping("/questions")
    public ResponseEntity<Page<QuestionDto>> getQuestions(
            @RequestParam(value = "type", required = false) QuestionType qType,
            @RequestParam(value = "tag", required = false) String tag,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(questionService.getQuestionsFilter(qType, tag, page, size));
    }

    @GetMapping("/questions/{id}")
    public ResponseEntity<QuestionDto> getQuestionById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(questionService.getQuestionById(id));
    }

    @DeleteMapping("/questions/{id}")
    public ResponseEntity<Map<String, String>> deleteQuestion(@PathVariable("id") Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.ok(Map.of("message", "Question deleted successfully."));
    }
}
