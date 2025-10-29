package com.auth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.auth.model.response.ApiResponse;
import com.auth.service.IPermissionService;

@RestController
@RequestMapping("/permission")
public class PermissionController {

	@Autowired
	private IPermissionService permissionService;
	
	@GetMapping("/get-permission")
	public ResponseEntity<ApiResponse>  getAllPermission(){
		return ResponseEntity.ok(this.permissionService.getAllPermissions());
	}
}
