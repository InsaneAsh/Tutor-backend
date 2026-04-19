package com.vava.backend.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vava.backend.Enum.QuestionDifficulty;
import com.vava.backend.Enum.QuestionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "questions")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String questionText;
    @Enumerated(EnumType.STRING)
    private QuestionType type;
    private String subject;
    @Enumerated(EnumType.STRING)
    private QuestionDifficulty difficulty;
    private String explanation;
    private Integer marks;
    private Boolean status;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL)
    private List<Option> options = new ArrayList<>();
    private String correctAnswer;
    private LocalDateTime createdAt;
}