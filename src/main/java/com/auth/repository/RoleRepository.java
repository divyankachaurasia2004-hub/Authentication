package com.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.auth.model.Role;
import com.auth.model.RoleName;

public interface RoleRepository extends JpaRepository<Role, String> {

	 Optional<Role> findByRoleName(String roleName);
	    boolean existsByRoleName(String roleName);
	    
}
