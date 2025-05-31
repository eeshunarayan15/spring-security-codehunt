package com.codehunt.security.config;

import java.security.Key;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JwtToken {
    @Value("${jwt.validity}")
    long JWT_VALIDITY;

    @Value("${secret.key}")
    String SECRET_KEY;

    public String generateMyToken(UserDetails userDetails) {
        System.out.println("JwtToken Class : extracting the user Details" + userDetails.getUsername()
                + userDetails.getPassword() + userDetails.getAuthorities());
        String emailId = userDetails.getUsername();
        List<String> roles = new ArrayList<>();

        for (GrantedAuthority grantedAuthority : userDetails.getAuthorities()) {
            String role = grantedAuthority.getAuthority();
            System.out.println(role);
            roles.add(role);
        }
        Map<String, Object> hashMap = new HashMap<>();
        hashMap.put("roles", roles);

        System.out.println("JwtToken Class : jwt token generation Started");
        String token = Jwts.builder()
                .claims(hashMap)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + JWT_VALIDITY))
                .signWith(key())
                .compact();
        return token;
    }

    private Key key() {
        System.out.println("JwtToken Class : key Method is being called");
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    public String getJwtFromHeader(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        log.debug("Authorization Header: {}", bearerToken);
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7); // Remove Bearer prefix
        }
        return null;
    }

    public boolean validateJwtToken(String authToken) {
        System.out.println("JwtToken Class : validateJwtToken is being used to validate the token");
        try {
            System.out.println("Validate");
            Jwts.parser().verifyWith((SecretKey) key()).build().parseSignedClaims(authToken);
            return true;
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }

    public String getUserNameFromJwtToken(String token) {
        System.out.println(
                "JwtToken class : getUsernameFromTokenFromJwtToken is being used to extract the emailId from token");
        return Jwts.parser()
                .verifyWith((SecretKey) key())
                .build().parseSignedClaims(token)
                .getPayload().getSubject();
    }
}