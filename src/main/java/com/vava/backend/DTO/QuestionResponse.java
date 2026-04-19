package com.vava.backend.DTO;

import com.vava.backend.Enum.QuestionDifficulty;
import com.vava.backend.Enum.QuestionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuestionResponse {

    private Long id;
    private String questionText;
    private QuestionType type;
    private String subject;
    private QuestionDifficulty difficulty;
    private String explanation;
    private Integer marks;
    private Boolean status;
    private String correctAnswer;
    private List<OptionResponse> options;
    private LocalDateTime createdAt;
}
