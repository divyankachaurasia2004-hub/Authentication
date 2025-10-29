package com.auth.service;
import org.springframework.security.core.userdetails.UserDetails;

import com.auth.model.User;
import com.auth.model.request.UserRequest;
import com.auth.model.response.ApiResponse;

public interface IUserService {

    public ApiResponse getAllUsers();
    
    public ApiResponse getUserById(String id);
    
    public UserDetails loadUserByUsername(String username);

    public ApiResponse createUser(UserRequest user);

    public ApiResponse updateUser(String id);
    
    public ApiResponse deleteUser(String id);
}
