package com.sqllab.controller;

import com.sqllab.dto.UserDto;
import com.sqllab.service.ExcelImportService;
import com.sqllab.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/instructor/students")
public class InstructorStudentController {

    private final StudentService studentService;
    private final ExcelImportService excelImportService;

    public InstructorStudentController(StudentService studentService, ExcelImportService excelImportService) {
        this.studentService = studentService;
        this.excelImportService = excelImportService;
    }

    @PostMapping
    public ResponseEntity<UserDto> addStudent(@RequestBody Map<String, Object> payload) {
        String name = (String) payload.get("name");
        String email = (String) payload.get("email");
        String password = (String) payload.get("password");
        Long batchId = payload.get("batchId") != null ? Long.valueOf(payload.get("batchId").toString()) : null;
        String rollNo = (String) payload.get("rollNo");

        return ResponseEntity.ok(studentService.addStudent(name, email, password, batchId, rollNo));
    }

    @PostMapping("/bulk-upload")
    public ResponseEntity<ExcelImportService.ImportResult> bulkUpload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "batchId", required = false) Long batchId) throws IOException {
        
        return ResponseEntity.ok(excelImportService.importStudentsFromExcel(file.getInputStream(), batchId));
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> getStudents(@RequestParam(value = "batchId", required = false) Long batchId) {
        return ResponseEntity.ok(studentService.getStudents(batchId));
    }

    @PutMapping("/{id}/batch")
    public ResponseEntity<UserDto> reassignBatch(@PathVariable("id") Long studentId,
                                                 @RequestBody Map<String, Object> payload) {
        Long batchId = payload.get("batchId") != null ? Long.valueOf(payload.get("batchId").toString()) : null;
        return ResponseEntity.ok(studentService.reassignBatch(studentId, batchId));
    }
}
