package com.vava.backend.Service;

import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.vava.backend.DTO.InstitutionSignUpDTO;
import com.vava.backend.DTO.TeacherSignUpDTO;
import com.vava.backend.Entity.InstitutionSignUp;
import com.vava.backend.Entity.TeacherSignUp;
import com.vava.backend.Repository.TeacherSignUpRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TeacherSignUpService {
	private final TeacherSignUpRepo tsRepo;
	private final ModelMapper mapper;
	
	public TeacherSignUpDTO signup(TeacherSignUpDTO dto) {

        // Check if email already exists
        if (tsRepo.findByEmail(dto.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        TeacherSignUp saved = tsRepo.save(mapper.map(dto, TeacherSignUp.class));
        return mapper.map(saved, TeacherSignUpDTO.class);
    }
	
	public Boolean login(TeacherSignUpDTO dto) {
		
		Optional<TeacherSignUp> container = tsRepo.findByEmail(dto.getEmail());
		if(!dto.getPassword().equalsIgnoreCase(container.get().getPassword())) return false;
		
		return true;
	}
}
