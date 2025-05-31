package com.codehunt.security.controller;

import com.codehunt.security.entities.SignUpRequest;
import com.codehunt.security.repository.SignUpRequestRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.codehunt.security.config.JwtToken;
import com.codehunt.security.dto.LoginRequestDTO;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/public/api")
public class MyController {
    private final AuthenticationManager authenticationManager;
    private final JwtToken jwtToken;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final SignUpRequestRepository signUpRequestRepository;

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequestDTO loginRequestDTO) {
        try {
            System.out.println("Login attempt: " + loginRequestDTO.getEmailId());
            System.out.println("Login request: " + loginRequestDTO.getPassword());

            String email = loginRequestDTO.getEmailId();
            String password = loginRequestDTO.getPassword();
            UserDetails userDetails = authenticate(email, password);

            System.out.println("UserDetails: " + userDetails);
            String token = jwtToken.generateMyToken(userDetails);

            return ResponseEntity.ok()
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .body("Login Successful");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(403).body("Login Failed");
        }
    }

    private UserDetails authenticate(String email, String password) {
        System.out.println("Controller authenticate method is being called");
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(email, password);
        System.out.println("New UsernamePasswordAuthenticationToken is being called: " + authToken);

        Authentication authenticate = authenticationManager.authenticate(authToken);
        System.out.println(
                "AuthenticationManager: authenticate is being called: Passed the current token: " + authenticate);

        UserDetails userDetails = (UserDetails) authenticate.getPrincipal();
        System.out.println("With authenticate object converted to UserDetailsObject: " + userDetails);
        return userDetails;
    }

    @PostMapping("/signup")
    public ResponseEntity<SignUpRequest> signUp(@RequestBody SignUpRequest signUpRequest) {
        System.out.println("Signup request received for email: " + signUpRequest.getEmailId());

        String password = signUpRequest.getPassword();
        String encodedPassword = bCryptPasswordEncoder.encode(password);
        signUpRequest.setPassword(encodedPassword);

        SignUpRequest saved = signUpRequestRepository.save(signUpRequest);
        System.out.println("User signup successful for email: " + saved.getEmailId());

        return ResponseEntity.ok().body(saved);
    }
}