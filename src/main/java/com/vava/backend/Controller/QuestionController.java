package com.vava.backend.Controller;

import com.vava.backend.DTO.ListResponse;
import com.vava.backend.DTO.QuestionRequest;
import com.vava.backend.DTO.QuestionResponse;
import com.vava.backend.Service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/question")
@RequiredArgsConstructor
public class QuestionController {
    private final QuestionService questionService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createQuestion(@RequestBody QuestionRequest request) {
        questionService.createQuestion(request);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Question added successfully.");
        return ResponseEntity.status(201).body(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<QuestionResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(questionService.findByid(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createQuestion(@PathVariable Long id, @RequestBody QuestionRequest request) {
        questionService.updateQuestion(id, request);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Question added successfully.");
        return ResponseEntity.status(201).body(result);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ListResponse<QuestionResponse> getAllQuestions(
            @RequestParam int page,
            @RequestParam int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String difficulty) {

        return questionService.getAllQuestions(page, size, type, subject, difficulty);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> importQuestions(@RequestParam MultipartFile file) {
        questionService.importQuestions(file);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Questions imported successfully.");
        return ResponseEntity.status(201).body(result);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
        questionService.toggleStatus(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Status updated successfully.");
        return ResponseEntity.status(201).body(result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteById(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Status updated successfully.");
        return ResponseEntity.ok(result);
    }
}
