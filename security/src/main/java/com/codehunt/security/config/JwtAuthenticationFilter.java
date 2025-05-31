package com.codehunt.security.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtToken jwtToken;
    private final MyUserDetailsService myUserDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        log.debug("JwtAuthenticationFilter called for URI: {}", request.getRequestURI());
        try {
            System.out.println(
                    "JwtAuthenticationFilter Class : Using the parseJwt method to extract jwt from the header");
            String jwt = parseJwt(request);
            if (jwt != null && jwtToken.validateJwtToken(jwt)) {
                System.out.println(
                        "JwtAuthenticationFilter class jwt token validation completed and extracting the emailId from the jwt");
                String username = jwtToken.getUserNameFromJwtToken(jwt);
                System.out.println("Extraction of user name from the jwt token is completed: " + username);

                System.out.println(
                        "JwtAuthenticationFilter Class : using MyUserDetailsService to load the UserDetails from DB based on username extracted from jwt");
                UserDetails userDetails = myUserDetailsService.loadUserByUsername(username);
                System.out.println(
                        "JwtAuthenticationFilter Class : UserNamePasswordAuthentication class constructor is being used for authentication");

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                log.debug("Roles from JWT: {}", userDetails.getAuthorities());

                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
                System.out.println("JwtAuthenticationFilter Class : Authentication set in SecurityContextHolder");
            }
        } catch (Exception e) {
            System.out.println("JwtAuthenticationFilter Class : Error in authentication: " + e.getMessage());
            log.error("Cannot set user authentication: {}", e);
        }

        filterChain.doFilter(request, response);
    }

    private String parseJwt(HttpServletRequest request) {
        System.out.println("JwtAuthenticationFilter : parseJwt method is being used to extract jwt token from header");
        String jwt = jwtToken.getJwtFromHeader(request);
        log.debug("JwtAuthenticationFilter: JWT token: {}", jwt);
        return jwt;
    }
}