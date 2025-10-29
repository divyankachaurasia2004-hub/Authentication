package com.auth.service.impl;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.auth.model.Permission;
import com.auth.model.Role;
import com.auth.model.request.PermissionRequest;
import com.auth.model.request.PermissionUpdateRequest;
import com.auth.model.request.RolePermissionUpdateRequest;
import com.auth.model.request.RoleRequest;
import com.auth.model.response.ApiResponse;
import com.auth.repository.PermissionRepository;
import com.auth.repository.RoleRepository;
import com.auth.service.IRoleService;

@Service
public class RoleServiceImpl implements IRoleService {

   @Autowired
    private  RoleRepository roleRepo;
   @Autowired
    private  PermissionRepository permRepo;

   public ApiResponse createRole(RoleRequest roleRequest) {
	   if (roleRequest.getRoleName() == null || roleRequest.getRoleName().isBlank()) {
	        throw new IllegalArgumentException("Role name cannot be null or empty");
	    }

	    if (roleRepo.existsByRoleName(roleRequest.getRoleName())) {
	        return ApiResponse.builder()
	                .message("Role already exists: " + roleRequest.getRoleName())
	                .build();
	    }

	    if (roleRequest.getPermissions() == null || roleRequest.getPermissions().isEmpty()) {
	        throw new IllegalArgumentException("Permissions cannot be null or empty");
	    }

	    Set<Permission> permissions = new HashSet<>();

	    for (PermissionRequest permReq : roleRequest.getPermissions()) {
	        if (permReq.getName() == null || permReq.getName().isBlank()) continue;
	        if (permReq.getCategory() == null || permReq.getCategory().isBlank()) continue;

	        Permission permission = permRepo.findByName(permReq.getName())
	                .orElseGet(() -> permRepo.save(
	                        Permission.builder()
	                                .name(permReq.getName())
	                                .description("Auto-created permission for " + permReq.getName())
	                                .category(permReq.getCategory())
	                                .build()
	                ));
	        permissions.add(permission);
	    }

	    Role role = Role.builder()
	            .roleName(roleRequest.getRoleName())
	            .description(roleRequest.getDescription())
	            .permissionCount(roleRequest.getPermissionCount())
	            .permissions(permissions)
	            .build();

	    roleRepo.save(role);

	    return ApiResponse.builder()
	            .message("Role created successfully with assigned permissions across multiple categories")
	            .response(role)
	            .build();
	}

   @Override
   public ApiResponse updateRolePermissions(RolePermissionUpdateRequest request) {
       String roleName = request.getRoleName();
       if (roleName == null || roleName.isBlank()) {
           throw new IllegalArgumentException("Role name cannot be null or empty");
       }

       Role role = roleRepo.findByRoleName(roleName)
               .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleName));

       Set<Permission> permissions = new HashSet<>();

       // Iterate through each category group
       for (PermissionUpdateRequest permReq : request.getPermissions()) {
           if (permReq.getName() == null || permReq.getCategory() == null) continue;

           // Split names by comma and trim spaces
           String[] names = permReq.getName().split(",");

           for (String name : names) {
               String trimmedName = name.trim();
               if (trimmedName.isEmpty()) continue;

               Permission permission = permRepo.findByName(trimmedName)
                       .orElseGet(() -> permRepo.save(
                               Permission.builder()
                                       .name(trimmedName)
                                       .category(permReq.getCategory())
                                       .description("Auto-created permission for " + trimmedName)
                                       .build()
                       ));

               permissions.add(permission);
           }
       }

       role.setPermissions(permissions);
       roleRepo.save(role);

       return ApiResponse.builder()
               .message("Permissions updated successfully for role: " + roleName)
               .response(role)
               .build();
   }

   @Override
   public ApiResponse findAllRoles() {
	List<Role> all = this.roleRepo.findAll();
	return ApiResponse.builder().message("Role fetch successfully").response(all).build();
   }

}
