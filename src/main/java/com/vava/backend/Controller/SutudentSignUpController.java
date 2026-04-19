package com.vava.backend.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vava.backend.DTO.StudentSignUpDTO;
import com.vava.backend.Service.StudentSignUpService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
@CrossOrigin("http://localhost:3000")
public class SutudentSignUpController {
	private final StudentSignUpService ssServ;
	@PostMapping("/signup")
    public ResponseEntity<StudentSignUpDTO> signup(@RequestBody StudentSignUpDTO request) {
        return ResponseEntity.ok(ssServ.signup(request));
    }
	
	@PostMapping("/login")
	public ResponseEntity<String> login(@RequestBody StudentSignUpDTO dto){
		if(ssServ.login(dto)) return ResponseEntity.ok("Success");
		else return ResponseEntity.ok("Email or password is not correct");
	}
}
