package com.auth.config.security.filter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.auth.service.IUserService;
import com.auth.utils.JwtUtils;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class SecurityFilter extends OncePerRequestFilter{

	

    private final JwtUtils jwtUtils;
    private final IUserService userDetailsService;
    
    
    private final Map<String, Bucket> rateLimitCache = new ConcurrentHashMap<>();

    private Bucket createNewBucket() {
        // 5 requests per minute
        Bandwidth limit = Bandwidth.classic(5, Refill.greedy(5, Duration.ofMinutes(1)));
        return Bucket.builder().addLimit(limit).build();
    }

    
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
                                    throws ServletException, IOException, java.io.IOException {

        final String authHeader = request.getHeader("Authorization");
        final String token;
        final String username;
        // 🔹 Step 1: Rate limit by IP (you can switch to username later)
        String clientKey = request.getRemoteAddr(); // or use username when JWT is parsed

        // 🔹 Step 2: Create or get existing bucket
        Bucket bucket = rateLimitCache.computeIfAbsent(clientKey, k -> createNewBucket());

        // 🔹 Step 3: Try to consume a token
        if (!bucket.tryConsume(1)) {
            // Too many requests
            response.setStatus(429);
            response.getWriter().write("Too many requests. Please try again later.");
            return;
        }

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        token = authHeader.substring(7);
        username = jwtUtils.extractUsername(token);
      

           
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            System.err.println(username);
            if (jwtUtils.isTokenValid(token, userDetails)) {
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
    
}
