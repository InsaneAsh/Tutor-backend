package com.vava.backend.Service;

import com.vava.backend.DTO.TestDTO;
import com.vava.backend.Entity.Test;
import com.vava.backend.Entity.User;
import com.vava.backend.Repository.TestRepository;
import com.vava.backend.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TestService {
    private final TestRepository testRepository;
    private final UserRepository userRepository;
//    private final Authentication authentication;
//
//    private TestDTO createTest(TestDTO testDTO) {
//        String email = authentication.getName();
//        User user = userRepository.findByEmail(email)
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
//
//        Test newTest = new Test();
//        newTest.setId(null);
//        newTest.setTitle(testDTO.getTitle());
//        newTest.setDescription(testDTO.getDescription());
//        newTest.setStatus("INACTIVE");
//        newTest.setTotalMarks(testDTO.getTotalMarks());
//        newTest.setCreatedBy(user);
//
//        Test savedTest = testRepository.save(newTest);
//
//        testDTO.setId(savedTest.getId());
//        testDTO.setStatus(savedTest.getStatus());
//        return testDTO;
//    }
}
