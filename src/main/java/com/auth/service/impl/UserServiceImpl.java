package com.auth.service.impl;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.auth.model.User;
import com.auth.model.request.UserRequest;
import com.auth.model.response.ApiResponse;
import com.auth.repository.UserRepository;
import com.auth.service.IUserService;

@Service
public class UserServiceImpl implements IUserService ,   UserDetailsService{
	
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private UserRepository userRepository;

	@Override
	public ApiResponse getAllUsers() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ApiResponse getUserById(String id) {
		Optional<User> user = this.userRepository.getUserByIdAndIsDeletedFalseAndIsActiveTrue(id);
		return ApiResponse.builder().message("user fetched successfully").response(user).build();
	}

	@Override
	public ApiResponse createUser(UserRequest userRequest) {
	    // Validate unique email
	    if (userRepository.existsByEmail(userRequest.getEmail())) {
	        return ApiResponse.builder()
	                .statusCode(HttpStatus.BAD_REQUEST.value())
	                .message("Email already exists")
	                .build();
	    }

	    // Validate unique username
	    if (userRepository.existsByUsername(userRequest.getUsername())) {
	        return ApiResponse.builder()
	                .statusCode(HttpStatus.BAD_REQUEST.value())
	                .message("Username already exists")
	                .build();
	    }

	    // Encrypt password (recommended)
	    String encodedPassword = passwordEncoder.encode(userRequest.getPassword());

	    // Create and save user
	    User user = User.builder()
	            .username(userRequest.getUsername())
	            .fullName(userRequest.getFullName())
	            .email(userRequest.getEmail())
	            .password(encodedPassword)
	            .build();

	    this.userRepository.save(user);

	    return ApiResponse.builder()
	            .statusCode(HttpStatus.CREATED.value())
	            .message("User created successfully")
	        
	            .build();
	}


	@Override
	public ApiResponse updateUser(String id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ApiResponse deleteUser(String id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
	    User user = userRepository.findByEmail(username)
	            .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));

	    // Convert UserRoles -> GrantedAuthorities
	    List<SimpleGrantedAuthority> authorities = user.getUserRoles().stream()
	            .map(userRole -> new SimpleGrantedAuthority(userRole.getRole().getRoleName().toString())) // or whatever field stores role name
	            .toList();

	    return new org.springframework.security.core.userdetails.User(
	            user.getEmail(),
	            user.getPassword(),
	            authorities
	    );
	}
}