package com.auth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.auth.model.response.ApiResponse;
import com.auth.service.IUserService;

@RestController
@RequestMapping("/user")
public class UserController {

	
	@Autowired
	private IUserService userService;
	
	
	@GetMapping("/get-user")
	public ResponseEntity<ApiResponse> getUserDetails(@RequestParam String userId){
		return ResponseEntity.ok(this.userService.getUserById(userId));

	}
}
