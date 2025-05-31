package com.codehunt.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class SecurityCofig {
        private final JwtAuthenticationFilter jwtAuthenticationFilter;

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                System.out.println("SecurityConfig : SecurityFilterChain Method is being used ");

                http
                                .csrf(AbstractHttpConfigurer::disable)
                                .authorizeHttpRequests((authorizeHttpRequests) -> {
                                        System.out.println("SecurityConfig : Configuring authorization rules");
                                        authorizeHttpRequests
                                                        .requestMatchers("/public/admin/**").hasRole("ADMIN")
                                                        .requestMatchers("/api/transactions/**")
                                                        .hasAnyRole("USER", "ADMIN")
                                                        .requestMatchers("/public/api/**").permitAll()
                                                        .anyRequest().authenticated();
                                })
                                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                                .sessionManagement(ses -> {
                                        System.out.println("SecurityConfig : Setting session management to STATELESS");
                                        ses.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
                                })
                                .formLogin(AbstractHttpConfigurer::disable);

                System.out.println("SecurityConfig : Security configuration completed");
                return http.build();
        }

        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
                        throws Exception {
                System.out.println("SecurityConfig : AuthenticationManager is being used ");
                AuthenticationManager authenticationManager = authenticationConfiguration.getAuthenticationManager();
                System.out.println("SecurityConfig : AuthenticationManager is being used " + authenticationManager);
                return authenticationManager;
        }

        @Bean
        public BCryptPasswordEncoder bCryptPasswordEncoder() {
                System.out.println("SecurityConfig : BcryptPasswordEncoder is being used ");
                return new BCryptPasswordEncoder();
        }
}
