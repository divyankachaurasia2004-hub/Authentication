package com.auth.service.impl;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.auth.model.Permission;
import com.auth.model.request.PermissionRequest;
import com.auth.model.response.ApiResponse;
import com.auth.repository.PermissionRepository;
import com.auth.service.IPermissionService;

@Service
public class PermissionServiceImpl implements IPermissionService{
	
	@Autowired
	private PermissionRepository repo;

	@Override
	public ApiResponse createPermission(PermissionRequest permissionRequest) {
		  Permission permission = repo.findByName(permissionRequest.getName())
	                .orElseGet(() -> {
	                    Permission newPermission = Permission.builder()
	                            .name(permissionRequest.getName())
	                            .description(permissionRequest.getDescription())
	                            .category(permissionRequest.getCategory())
	                            .build();
	                    return repo.save(newPermission);
	                });

	        return ApiResponse.builder()
	                .message("Permission created or fetched successfully")
	                .response(permission)
	                .build();
	}

	@Override
	public ApiResponse getAllPermissions() {
		 List<Permission> all = repo.findAll();
	        return ApiResponse.builder()
	                .message("Permissions fetched successfully")
	                .response(all)
	                .build();
	}

}
