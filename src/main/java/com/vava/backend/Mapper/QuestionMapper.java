package com.vava.backend.Mapper;

import com.vava.backend.DTO.OptionRequest;
import com.vava.backend.DTO.OptionResponse;
import com.vava.backend.DTO.QuestionRequest;
import com.vava.backend.DTO.QuestionResponse;
import com.vava.backend.Entity.Option;
import com.vava.backend.Entity.Question;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class QuestionMapper {

    public static Question toEntity(QuestionRequest request) {
        if (request == null) {
            return null;
        }

        Question question = new Question();

        question.setQuestionText(request.getQuestionText().trim());
        question.setType(request.getType());
        question.setSubject(request.getSubject());
        question.setDifficulty(request.getDifficulty());
        question.setExplanation(request.getExplanation());
        question.setMarks(request.getMarks());
        question.setStatus(request.getStatus());
        question.setCorrectAnswer(request.getCorrectAnswer());

        // Map options
        if (request.getOptions() != null) {
            List<Option> options = request.getOptions().stream()
                    .map(optionRequest -> toOptionEntity(optionRequest, question))
                    .collect(Collectors.toList());

            question.setOptions(options);
        }

        return question;
    }

    public static Option toOptionEntity(OptionRequest request, Question question) {
        Option option = new Option();
        option.setText(request.getText());
        option.setIsCorrect(request.getIsCorrect());
        option.setQuestion(question);
        return option;
    }

    public static QuestionResponse toResponse(Question question) {
        if (question == null) {
            return null;
        }

        return new QuestionResponse(
                question.getId(),
                question.getQuestionText(),
                question.getType(),
                question.getSubject(),
                question.getDifficulty(),
                question.getExplanation(),
                question.getMarks(),
                question.getStatus(),
                question.getCorrectAnswer(),
                mapOptions(question.getOptions()),
                question.getCreatedAt()
        );
    }

    public static List<OptionResponse> mapOptions(List<Option> options) {
        if (options == null) return Collections.emptyList();

        return options.stream()
                .map(option -> new OptionResponse(
                        option.getId(),
                        option.getText(),
                        option.getIsCorrect()
                ))
                .collect(Collectors.toList());
    }
}