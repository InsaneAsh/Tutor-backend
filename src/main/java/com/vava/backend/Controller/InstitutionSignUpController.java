package com.vava.backend.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vava.backend.DTO.InstitutionSignUpDTO;

import com.vava.backend.Service.InstitutionSignUpService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/institution")
@RequiredArgsConstructor
public class InstitutionSignUpController {
	private final InstitutionSignUpService serv;
	
	@PostMapping("/signup")
    public ResponseEntity<InstitutionSignUpDTO> signup(@RequestBody InstitutionSignUpDTO request) {
        return ResponseEntity.ok(serv.signup(request));
    }
	
	@PostMapping("/login")
	public ResponseEntity<String> login(@RequestBody InstitutionSignUpDTO dto){
		if(serv.login(dto)) return ResponseEntity.ok("Success");
		else return ResponseEntity.ok("Email or password is not correct");
	}
}
