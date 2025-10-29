package com.auth.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.auth.model.RefreshTokenRequest;
import com.auth.model.request.LoginRequest;
import com.auth.model.request.VerifyOtpRequest;
import com.auth.model.response.ApiResponse;
import com.auth.service.IAuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {
	
	@Autowired
	private IAuthService authService;
    
	@PostMapping("/login")
	public ResponseEntity<ApiResponse> login(@RequestBody LoginRequest loginRequest){
		return ResponseEntity.ok(this.authService.loginUser(loginRequest));
	}
	
	@PostMapping("/verifyOtp")
	public ResponseEntity<ApiResponse> verifyOtp(@RequestHeader("Authorization") String authHeader,@RequestBody VerifyOtpRequest verifyOtpRequest) throws Exception{
		return ResponseEntity.ok(this.authService.verifyOtp(authHeader, verifyOtpRequest));
	}
	
	 @PostMapping("/refresh")
	 public ResponseEntity<ApiResponse> refresh(@RequestBody RefreshTokenRequest request) {
	     return ResponseEntity.ok(authService.refreshToken(request));
	 }
}