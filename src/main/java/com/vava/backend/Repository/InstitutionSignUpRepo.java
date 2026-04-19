package com.vava.backend.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vava.backend.Entity.InstitutionSignUp;



@Repository
public interface InstitutionSignUpRepo extends JpaRepository<InstitutionSignUp, Long>{
	Optional<InstitutionSignUp> findByEmail(String email);
}
