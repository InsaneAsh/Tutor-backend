package com.vava.backend.Service;

import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.vava.backend.DTO.InstitutionSignUpDTO;

import com.vava.backend.Entity.InstitutionSignUp;

import com.vava.backend.Repository.InstitutionSignUpRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InstitutionSignUpService {
	private final InstitutionSignUpRepo irepo;
	private final ModelMapper mapper;
	
	public InstitutionSignUpDTO signup(InstitutionSignUpDTO dto) {

        // Check if email already exists
        if (irepo.findByEmail(dto.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        InstitutionSignUp saved = irepo.save(mapper.map(dto, InstitutionSignUp.class));
        return mapper.map(saved, InstitutionSignUpDTO.class);
    }
	
	public Boolean login(InstitutionSignUpDTO dto) {
		
		Optional<InstitutionSignUp> container = irepo.findByEmail(dto.getEmail());
		if(!dto.getPassword().equalsIgnoreCase(container.get().getPassword())) return false;
		
		return true;
	}
}
