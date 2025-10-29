package com.auth.utils;
import java.util.Random;
import org.springframework.stereotype.Component;

@Component
public class AppUtils {
	
	public String generateOtp() {
	    int otp = 100000 + new Random().nextInt(900000); // 6-digit OTP
	    return String.valueOf(otp);
	}


}
