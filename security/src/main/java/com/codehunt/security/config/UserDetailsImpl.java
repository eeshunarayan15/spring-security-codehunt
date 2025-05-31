package com.codehunt.security.config;

import java.util.Collection;
import java.util.HashSet;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.codehunt.security.entities.SignUpRequest;

public class UserDetailsImpl implements UserDetails {

    private SignUpRequest signUpRequest;

    public UserDetailsImpl(SignUpRequest signUpRequest) {
        System.out.println("UserDetailsImpl : Constructor is called with signUpRequest: " + signUpRequest);
        this.signUpRequest = signUpRequest;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        System.out.println("UserDetailsImpl : getAuthorities method is called");
        HashSet<SimpleGrantedAuthority> set = new HashSet<>();
        if (signUpRequest.getRoles() != null) {
            // Loops through all roles in the roles set and adds each as a GrantedAuthority.
            // Supports multiple roles for each user.
            for (String role : signUpRequest.getRoles()) {
                set.add(new SimpleGrantedAuthority(role));
            }
        }
        return set;
    }

    @Override
    public String getPassword() {
        System.out.println("UserDetailsImpl : getPassword method is called");
        return signUpRequest.getPassword();
    }

    @Override
    public String getUsername() {
        System.out.println("UserDetailsImpl : getUsername method is called");
        return signUpRequest.getEmailId();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}