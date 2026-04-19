package com.vava.backend.DTO;

import com.vava.backend.Entity.Question;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class TestDTO {
    private Long id;
    private String title;
    private String description;
    private String status;
    private int totalMarks;
    private List<Question> questions = new ArrayList<>();
}
