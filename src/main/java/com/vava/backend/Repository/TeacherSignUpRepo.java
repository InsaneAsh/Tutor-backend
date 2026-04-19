package com.vava.backend.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;


import com.vava.backend.Entity.TeacherSignUp; 

@Service
public interface TeacherSignUpRepo extends JpaRepository<TeacherSignUp, Long>{
	Optional<TeacherSignUp> findByEmail(String email);
}
