package com.vava.backend.Service;

import com.opencsv.CSVReader;
import com.vava.backend.DTO.ListResponse;
import com.vava.backend.DTO.PaginationDTO;
import com.vava.backend.DTO.QuestionRequest;
import com.vava.backend.DTO.QuestionResponse;
import com.vava.backend.Entity.Option;
import com.vava.backend.Entity.Question;
import com.vava.backend.Enum.QuestionDifficulty;
import com.vava.backend.Enum.QuestionType;
import com.vava.backend.Exception.BadRequestException;
import com.vava.backend.Mapper.QuestionMapper;
import com.vava.backend.Repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepo;

    @Transactional
    public void createQuestion(QuestionRequest request) {
        if(questionRepo.existsByQuestionTextAndId(request.getQuestionText(), null)) {
            throw new BadRequestException("Question Text already present!");
        }
        Question newQuestion = QuestionMapper.toEntity(request);
        newQuestion.setStatus(true);
        newQuestion.setCreatedAt(LocalDateTime.now());
        questionRepo.save(newQuestion);
    }

    @Transactional
    public void updateQuestion(Long id, QuestionRequest request) {
        if(questionRepo.existsByQuestionTextAndId(request.getQuestionText(), null)) {
            throw new BadRequestException("Question Text already present!");
        }
        Question existingQuestion = questionRepo.findById(id)
                .orElseThrow(() -> new BadRequestException("Question not found with id: " + id));
        if(request.getQuestionText() != null) existingQuestion.setQuestionText(request.getQuestionText().trim());
        if(request.getType() != null) existingQuestion.setType(request.getType());
        if(request.getSubject() != null) existingQuestion.setSubject(request.getSubject());
        if(request.getDifficulty() != null) existingQuestion.setDifficulty(request.getDifficulty());
        if(request.getExplanation() != null) existingQuestion.setExplanation(request.getExplanation());
        if(request.getMarks() != null) existingQuestion.setMarks(request.getMarks());
        if(request.getStatus() != null) existingQuestion.setStatus(request.getStatus());
        if(request.getMarks() != null) existingQuestion.setMarks(request.getMarks());
        if(request.getCorrectAnswer() != null) existingQuestion.setCorrectAnswer(request.getCorrectAnswer());
        if(request.getOptions() != null) {
            existingQuestion.getOptions().clear();
            List<Option> options = request.getOptions().stream()
                    .map(optionRequest -> QuestionMapper.toOptionEntity(optionRequest, existingQuestion))
                    .toList();

            existingQuestion.getOptions().addAll(options);
        }
        questionRepo.save(existingQuestion);
    }

    public QuestionResponse findByid(Long id) {
        Question existingQuestion = questionRepo.findById(id)
                .orElseThrow(() -> new BadRequestException("Question not found with id: " + id));
        return QuestionMapper.toResponse(existingQuestion);
    }

    public ListResponse<QuestionResponse> getAllQuestions(Integer page, Integer size, String type, String subject, String difficulty) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());

        Page<Question> pages = questionRepo.findQuestionsWithFilters(type, subject, difficulty, true, pageable);

        List<QuestionResponse> responses = pages.getContent().stream()
                .map(QuestionMapper::toResponse).toList();

        PaginationDTO paginationDTO = new PaginationDTO();
        paginationDTO.setPageCount(pages.getTotalPages());
        paginationDTO.setPageSize(pages.getSize());
        paginationDTO.setCurrentPage(pages.getNumber() + 1);
        paginationDTO.setTotal(pages.getTotalElements());

        return new ListResponse<>(paginationDTO, responses);
    }

    public void importQuestions(MultipartFile file) {
        if(file == null || file.isEmpty()) {
            throw new BadRequestException("File is required!");
        }
        String fileName = file.getOriginalFilename();

        try {
            if(fileName.endsWith(".csv")) {
                parseCsv(file);
            } else if(fileName.endsWith(".xlsx") || fileName.endsWith(".xls")) {
                parseExcel(file);
                throw new RuntimeException("Unsupported file format");
            }
        } catch (Exception e) {
            throw new BadRequestException("Failed to import questions: " + e.getMessage());
        }
    }

    public void toggleStatus(Long id) {
        Question existingQuestion = questionRepo.findById(id)
                .orElseThrow(() -> new BadRequestException("Question not found with id: " + id));
        existingQuestion.setStatus(!existingQuestion.getStatus());
        questionRepo.save(existingQuestion);
    }

    public void deleteQuestion(Long id) {
        Question existingQuestion = questionRepo.findById(id)
                .orElseThrow(() -> new BadRequestException("Question not found with id: " + id));
        questionRepo.delete(existingQuestion);
    }

    private void parseCsv(MultipartFile file) throws Exception {
        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            List<String[]> rows = reader.readAll();

            // Skip header
            for (int i = 1; i < rows.size(); i++) {
                processRow(rows.get(i));
            }
        }
    }

    private void parseExcel(MultipartFile file) throws Exception {
        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        for(int i = 1; i < sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);

            String[] data = new String[11];
            for(int j = 0; j < 11; j++) {
                Cell cell = row.getCell(j);
                data[j] = cell == null ? "" : cell.toString();
            }

            processRow(data);
        }
    }

    private void processRow(String[] row) {

        // Expected columns:
        // questionText,type,subject,difficulty,explanation,marks,option1,option2,option3,option4,correct

        Question question = new Question();

        question.setQuestionText(row[0]);

        QuestionType type = QuestionType.valueOf(row[1].toUpperCase());
        question.setType(type);

        question.setSubject(row[2]);

        QuestionDifficulty difficulty = QuestionDifficulty.valueOf(row[3].toUpperCase());
        question.setDifficulty(difficulty);

        question.setExplanation(row[4]);
        question.setMarks(Integer.parseInt(row[5]));
        question.setStatus(true);
        question.setCreatedAt(LocalDateTime.now());

        String correct = row[10];

        // Logic based on type
        if (type == QuestionType.MCQ) {

            List<Option> options = new ArrayList<>();

            for (int i = 6; i <= 9; i++) {
                if (row[i] != null && !row[i].isEmpty()) {
                    Option option = new Option();
                    option.setText(row[i]);
                    if(option.getText() != null && option.getText().equals(correct)) option.setIsCorrect(true);
                    option.setQuestion(question);
                    options.add(option);
                }
            }

            question.setOptions(options);
            question.setCorrectAnswer(correct);

        } else {
            // Non-MCQ → no options
            question.setCorrectAnswer(correct);
            question.setOptions(new ArrayList<>());
        }

        validateQuestion(question);

        questionRepo.save(question);
    }

    private void validateQuestion(Question question) {

        if (question.getQuestionText() == null || question.getQuestionText().isEmpty()) {
            throw new BadRequestException("Question text is required");
        }

        if (question.getType() == QuestionType.MCQ) {

            if (question.getOptions().size() < 2) {
                throw new BadRequestException("MCQ must have at least 2 options");
            }

            boolean correctExists = question.getOptions().stream()
                    .anyMatch(opt -> opt.getText().equals(question.getCorrectAnswer()));

            if (!correctExists) {
                throw new BadRequestException("Correct answer must match one of the options");
            }
        }
    }
}
