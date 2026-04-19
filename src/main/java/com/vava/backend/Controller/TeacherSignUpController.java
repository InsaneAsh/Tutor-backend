package com.vava.backend.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vava.backend.DTO.TeacherSignUpDTO;
import com.vava.backend.Service.TeacherSignUpService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class TeacherSignUpController {
	private final TeacherSignUpService serv;
	
	@PostMapping("/signup")
    public ResponseEntity<TeacherSignUpDTO> signup(@RequestBody TeacherSignUpDTO request) {
        return ResponseEntity.ok(serv.signup(request));
    }
	
	@PostMapping("/login")
	public ResponseEntity<String> login(@RequestBody TeacherSignUpDTO dto){
		if(serv.login(dto)) return ResponseEntity.ok("Success");
		else return ResponseEntity.ok("Email or password is not correct");
	}
}
