package com.auth.service;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.auth.model.RefreshTokenRequest;
import com.auth.model.request.LoginRequest;
import com.auth.model.request.VerifyOtpRequest;
import com.auth.model.response.ApiResponse;

public interface IAuthService {

	public ApiResponse loginUser(LoginRequest loginRequest);
	
	public ApiResponse verifyOtp( @RequestHeader("Authorization") String authHeader, VerifyOtpRequest verifyOtpRequest) throws Exception;
	
	public ApiResponse refreshToken(RefreshTokenRequest refreshTokenRequest);
	
}
