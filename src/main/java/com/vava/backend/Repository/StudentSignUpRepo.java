package com.vava.backend.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vava.backend.Entity.StudentSignUp;
@Repository
public interface StudentSignUpRepo extends JpaRepository<StudentSignUp, Long>{
	Optional<StudentSignUp> findByEmail(String email);
}
