package com.auth.model.request;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoginRequest {
	 @Email(message = "Please provide a valid email address")
	    @NotBlank(message = "Email is required")
	    @Pattern(
	        regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$",
	        message = "Email must be a valid format (e.g. user@example.com)"
	    )
	    @Column(nullable = false, unique = true)
	    private String email;


	    @NotBlank(message = "Password is required")
	    @Size(min = 8, message = "Password must contain at least 8 characters")
	    // Strong password validation (at least 1 uppercase, 1 lowercase, 1 number, 1 special char)
	   @Pattern(
	        regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$",
	        message = "Password must contain upper, lower, number, and special character"
	    )
	    @Column(nullable = false)
	    private String password;
}
