package com.vava.backend.DTO;

import com.vava.backend.Enum.QuestionDifficulty;
import com.vava.backend.Enum.QuestionType;
import lombok.Data;

import java.util.List;

@Data
public class QuestionRequest {
    private String questionText;
    private QuestionType type;
    private String subject;
    private QuestionDifficulty difficulty;
    private String explanation;
    private Integer marks;
    private Boolean status;
    private String correctAnswer;
    List<OptionRequest> options;
}
