package com.auth.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VerifyOtpRequest {

	  @NotBlank(message = "OTP cannot be blank")
	  @Size(min = 6, max = 6, message = "OTP must be exactly 6 digits")
	  @Pattern(regexp = "\\d{6}", message = "OTP must contain only digits")
	private String otp;
}
