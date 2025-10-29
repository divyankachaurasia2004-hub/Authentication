package com.auth.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.auth.model.request.RolePermissionUpdateRequest;
import com.auth.model.request.RoleRequest;
import com.auth.model.response.ApiResponse;
import com.auth.service.IRoleService;

@RestController
@RequestMapping("/role")
public class RoleController {

	@Autowired
	private IRoleService roleService;

	@PostMapping("/create")
	public ResponseEntity<ApiResponse> createRole(@RequestBody RoleRequest roleRequest){
		return ResponseEntity.ok(this.roleService.createRole(roleRequest));
	}
	
	@PostMapping("/update-role")
	public ResponseEntity<ApiResponse> updateRole (@RequestBody RolePermissionUpdateRequest request){
		return ResponseEntity.ok(this.roleService.updateRolePermissions(request));
	}
	
	@GetMapping("/get-role")
	public ResponseEntity<ApiResponse> getRoles (){
		return ResponseEntity.ok(this.roleService.findAllRoles());
	}
}
