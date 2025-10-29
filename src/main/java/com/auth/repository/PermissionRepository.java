package com.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.auth.model.Permission;

public interface PermissionRepository extends JpaRepository<Permission, String> {

	Optional<Permission> findByName(String name);

	boolean existsByName(String permissionName);
}
