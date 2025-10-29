package com.auth.service;

import com.auth.model.request.PermissionRequest;
import com.auth.model.response.ApiResponse;

public interface IPermissionService {

	    public ApiResponse createPermission(PermissionRequest permissionRequest);

	    public ApiResponse getAllPermissions();
}
