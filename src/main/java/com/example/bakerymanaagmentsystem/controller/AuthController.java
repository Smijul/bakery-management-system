package com.example.bakerymanaagmentsystem.controller;


import com.example.bakerymanaagmentsystem.dto.LoginRequest;
import com.example.bakerymanaagmentsystem.util.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private  final AuthenticationManager authenticationManager;
    private  final JwtService service;

    public AuthController(AuthenticationManager authenticationManager, JwtService service) {
        this.authenticationManager = authenticationManager;
        this.service = service;
    }


    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.username(),
                            loginRequest.password()
                    )
            );
            UserDetails userDetails=(UserDetails) authentication.getPrincipal();
            String token=service.generateToken(userDetails);
            return ResponseEntity.ok(Map.of("token", token));

        }catch (Exception e) {
            // Print the error so you can see why it failed in IntelliJ
            e.printStackTrace();

            // Return a 401 Unauthorized status with a JSON error message
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid Credentials"));
        }
    }

}
