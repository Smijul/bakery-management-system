package com.example.bakerymanaagmentsystem.util;

import com.example.bakerymanaagmentsystem.service.MyUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private MyUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        // 1. Grab the "Authorization" header from the incoming React request
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        // 2. Check if the header exists and starts with "Bearer "
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7); // Cut off "Bearer " to get just the token string
            username = jwtService.extractUsername(token); // Use your scanner to read the name
        }

        // 3. If we found a name, and Spring hasn't logged them in yet for this specific request...
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Get the user's details from your database
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // 4. Ask the scanner: Is this token valid and not expired?
            if (jwtService.validateToken(token, userDetails)) {

                // 5. THE MAGIC HAPPENS HERE: Tell Spring Security "This user is good! Let them in!"
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 6. Pass the request along to the next step (which will be your DashboardController)
        filterChain.doFilter(request, response);
    }
}