package com.auth.config.security;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.auth.config.security.filter.SecurityFilter;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Autowired
	private SecurityFilter securityFilter;
	 
	 @Bean
	    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

	        http
	            .csrf(csrf -> csrf.disable())
	            .authorizeHttpRequests(auth -> auth
	                .requestMatchers("/auth/**").permitAll().requestMatchers("/user/**").authenticated()
	                
	                .anyRequest().authenticated()
	            )
	            .exceptionHandling(ex -> ex
	                .authenticationEntryPoint((request, response, authException) -> {
	                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
	                    response.setContentType("application/json");
	                    response.getWriter().write("""
	                        {
	                          "error": "Unauthorized - Invalid or missing token"
	                        }
	                    """);
	                })
	                .accessDeniedHandler((request, response, accessDeniedException) -> {
	                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
	                    response.setContentType("application/json");
	                    response.getWriter().write("""
	                        {
	                          "error": "Forbidden - You don't have access to this resource"
	                        }
	                    """);
	                })
	            )
	            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
	            .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class);
	          

	        return http.build();
	    }
}