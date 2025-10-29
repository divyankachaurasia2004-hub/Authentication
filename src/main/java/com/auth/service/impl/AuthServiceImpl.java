package com.auth.service.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestHeader;
import com.auth.exception.ResourceNotFoundException;
import com.auth.model.OtpData;
import com.auth.model.RefreshTokenRequest;
import com.auth.model.TokenType;
import com.auth.model.User;
import com.auth.model.request.LoginRequest;
import com.auth.model.request.VerifyOtpRequest;
import com.auth.model.response.ApiResponse;
import com.auth.repository.OtpRespository;
import com.auth.repository.UserRepository;
import com.auth.service.IAuthService;
import com.auth.utils.AppUtils;
import com.auth.utils.Constants;
import com.auth.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthServiceImpl implements IAuthService {

	@Autowired
    private  UserRepository userRepository;
	
	@Autowired
	private OtpRespository otpRepository;
	
	@Autowired
	private AppUtils appUtils;
	
	@Autowired
	private HttpServletRequest servletRequest;
	
	@Autowired
	private JwtUtils jwtUtils;
	
	@Autowired
	private BCryptPasswordEncoder encoder;

	@Override
	public ApiResponse loginUser(LoginRequest loginRequest) {
	   User user = this.userRepository.findByEmail(loginRequest.getEmail()).orElseThrow(()-> new ResourceNotFoundException("Email is not exists associated with any account"));
	   
	   if (!encoder.matches(loginRequest.getPassword(), user.getPassword())) {
		    throw new ResourceNotFoundException("Password does not match with this email");
		}
	   String otp = this.appUtils.generateOtp();
       OtpData otpData = OtpData.builder()
               .email(user.getEmail())
               .otp(otp)
               .expiry(Instant.now().plusSeconds(30))
               .build();
       
       this.otpRepository.deleteByEmail(user.getEmail());
       this.otpRepository.save(otpData);
	   
	   String authToken = this.jwtUtils.generateAuthToken(user.getEmail(), TokenType.LOGIN.toString());
     
	    Map<String, Object> data = new HashMap();
	    data.put("authToken", authToken);
	    data.put("otp", otp);
	    data.put("email", user.getEmail());

	    return ApiResponse.builder()
	            .statusCode(HttpStatus.OK.value())
	            .message("OTP sent successfully")
	            .response(data)
	            .build();
	}
	
	
	public ApiResponse verifyOtp(
	        @RequestHeader("Authorization") String authHeader,
	        VerifyOtpRequest verifyOtpRequest) throws Exception {

	    String token = null;
		String authorizationHeader = servletRequest.getHeader(Constants.AUTHORIZATION);
		if (authorizationHeader != null && authorizationHeader.startsWith(Constants.BEARER_PREFIX)) {
			token = authorizationHeader.substring(7); // Remove "Bearer " prefix
			   String email = jwtUtils.extractUsername(token);
			    String tokenType = jwtUtils.extractTokenType(token);

			    ApiResponse response = this.verifyOtp(email, verifyOtpRequest.getOtp(), token,tokenType);
			    return response;
		}
		throw new Exception("Inavlid token");

	 
	}

	
	public ApiResponse verifyOtp(String email, String enteredOtp, String token, String tokenType) {

	    OtpData otpData = otpRepository.findByEmail(email)
	            .orElseThrow(() -> new ResourceNotFoundException("No OTP found for this user"));

	    if (!TokenType.LOGIN.toString().equals(tokenType)) {
	        return ApiResponse.builder()
	                .statusCode(HttpStatus.BAD_REQUEST.value())
	                .message("Invalid token type. Expected LOGIN type.")
	                .build();
	    }

	    if (!jwtUtils.validateToken(token, email)) {
	        return ApiResponse.builder()
	                .statusCode(HttpStatus.UNAUTHORIZED.value())
	                .message("Invalid or expired JWT token.")
	                .build();
	    }

	    if (!otpData.getOtp().equals(enteredOtp)) {
	        return ApiResponse.builder()
	                .statusCode(HttpStatus.BAD_REQUEST.value())
	                .message("Invalid OTP.")
	                .build();
	    }
	    if (Instant.now().isAfter(otpData.getExpiry())) {
	        return ApiResponse.builder()
	                .statusCode(HttpStatus.BAD_REQUEST.value())
	                .message("OTP expired.")
	                .build();
	    }
	    otpRepository.delete(otpData);
	    String accessToken = jwtUtils.generateToken(Map.of("email", email),email,TokenType.ACCESS_TOKEN.toString());
	    
	    
	    String refreshToken = jwtUtils.generateRefreshToken(Map.of("email", email),email,TokenType.REFRESH_TOKEN.toString());
	    
	    Map<String, Object> data = new HashMap<>();
	    data.put("accessToken", accessToken);
	    data.put("refreshToken", refreshToken);
	    data.put("email", email);

	    return ApiResponse.builder()
	            .statusCode(HttpStatus.OK.value())
	            .message("OTP verified successfully.")
	            .response(data)
	            .build();
	}
	
	
	 public ApiResponse refreshToken(RefreshTokenRequest request) {
	        String username = this.jwtUtils.extractUsername(request.getRefreshToken());

	        if (jwtUtils.isTokenExpired(request.getRefreshToken())) {
	            throw new RuntimeException("Refresh token expired, login again");
	        }

	        var user = userRepository.findByEmail(username)
	                .orElseThrow(() -> new RuntimeException("User not found"));

	        String newAccessToken = jwtUtils.generateToken(Map.of("email", username),username,TokenType.ACCESS_TOKEN.toString());
	        
	        Map<String,Object> response = new HashMap<>();
	        response.put("NewAccessToken", newAccessToken);
	        
	        response.put("refresh", request.getRefreshToken());
	        return  ApiResponse.builder().message("new access token").response(response).build();
	        
	    }
}
