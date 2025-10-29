package com.auth.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.auth.model.UserRole;

public interface UserRoleRepository extends JpaRepository<UserRole, String> {



}
