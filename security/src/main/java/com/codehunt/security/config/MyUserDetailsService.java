package com.codehunt.security.config;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.codehunt.security.entities.SignUpRequest;
import com.codehunt.security.repository.SignUpRequestRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MyUserDetailsService implements UserDetailsService {

    private final SignUpRequestRepository signUpRequestRepository;

    @Override
    public UserDetails loadUserByUsername(String emailId) throws UsernameNotFoundException {
        System.out.println(
                "MyUserDetailsService : LoadUserByUserName method loading the username and password from database: "
                        + emailId);

        Optional<SignUpRequest> byEmailId = signUpRequestRepository.findByEmailId(emailId);
        System.out
                .println("MyUserDetailsService : LoadUserByUserName method loading the emailId From Db: " + byEmailId);

        if (byEmailId.isPresent()) {
            SignUpRequest user = byEmailId.get();
            System.out.println(
                    "MyUserDetailsService : LoadByUsername Method : user details if found current user: " + user);

            UserDetailsImpl userDetails = new UserDetailsImpl(user);
            System.out.println("MyUserDetailsService : Created UserDetailsImpl instance with user data");

            return userDetails;
        } else {
            System.out.println("MyUserDetailsService : User not found with emailId: " + emailId);
            throw new UsernameNotFoundException("User Not Found: " + emailId);
        }
    }
}