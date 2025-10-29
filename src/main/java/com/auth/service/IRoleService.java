package com.auth.service;

import java.util.Set;

import com.auth.model.RoleName;
import com.auth.model.request.RolePermissionUpdateRequest;
import com.auth.model.request.RoleRequest;
import com.auth.model.response.ApiResponse;

public interface IRoleService {


	    public ApiResponse createRole(RoleRequest roleRequest);

	    public ApiResponse updateRolePermissions(RolePermissionUpdateRequest request);
	    
	    public ApiResponse findAllRoles();
	    
}
