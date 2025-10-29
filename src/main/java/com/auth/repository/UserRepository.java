package com.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.auth.model.User;

public interface UserRepository extends JpaRepository<User, String> {

    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    
    
    Optional<User> findByEmail(String email);
    
    
	Optional<User> getUserByIdAndIsDeletedFalseAndIsActiveTrue(String id);
	
	Optional<User> findByUsername(String username);

}
