package com.vava.backend.Service;

import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vava.backend.DTO.ErrorResponse;
import com.vava.backend.DTO.StudentSignUpDTO;
import com.vava.backend.DTO.TeacherSignUpDTO;
import com.vava.backend.Entity.StudentSignUp;
import com.vava.backend.Entity.TeacherSignUp;
import com.vava.backend.Exception.BadRequestException;
import com.vava.backend.Repository.StudentSignUpRepo;

@Service
public class StudentSignUpService {
	@Autowired
	private StudentSignUpRepo ssuRepo;
	
	@Autowired
	private ModelMapper mapper;
	
	public StudentSignUpDTO signup(StudentSignUpDTO student) {

        // Check if email already exists
        if (ssuRepo.findByEmail(student.getEmail()).isPresent()) {
            throw new BadRequestException("Email already exists");
        } 	

        StudentSignUp saved = ssuRepo.save(mapper.map(student, StudentSignUp.class));
        return mapper.map(saved, StudentSignUpDTO.class);
    }
	
	public Boolean login(StudentSignUpDTO dto) {
		
		Optional<StudentSignUp> container = ssuRepo.findByEmail(dto.getEmail());
		if(!dto.getPassword().equalsIgnoreCase(container.get().getPassword())) return false;
		
		return true;
	}
}
