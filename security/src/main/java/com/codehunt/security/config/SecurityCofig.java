package com.codehunt.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityCofig {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        System.out.println("SecurityConfig : SecurityFilterChain Method is being used ");

        http
                .authorizeHttpRequests((authorizeHttpRequests) -> authorizeHttpRequests
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/**").hasRole("MEMBER"))
                .formLogin(withDefaults());
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        System.out.println("SecurityConfig : UserDetails Service is being used ");
        InMemoryUserDetailsManager inMemoryUserDetailsManager = new InMemoryUserDetailsManager();
        System.out.println("SecurityConfig : in UserDetails Service User is being created ");

        inMemoryUserDetailsManager.createUser(User
                .withUsername("member")
                .password(bCryptPasswordEncoder().encode(
                        "member1234"))
                .roles("MEMBER")
                .build());
        System.out.println("SecurityConfig : in UserDetails Service User is being created ");

        inMemoryUserDetailsManager.createUser(User
                .withUsername("admin")
                .password(bCryptPasswordEncoder().encode(
                        "admin1234"))
                .roles("ADMIN")
                .build());
        return inMemoryUserDetailsManager;
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {

        System.out.println("SecurityConfig : AuthenticationProvider  is being used ");
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider();
        System.out.println("SecurityConfig : AuthenticationProvider is being used and User DetailsService  is being setup ");

        daoAuthenticationProvider.setUserDetailsService(userDetailsService());
        daoAuthenticationProvider.setPasswordEncoder(bCryptPasswordEncoder());
        return daoAuthenticationProvider;

    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        System.out.println("SecurityConfig : AuthenticationManager is being used ");

        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        System.out.println("SecurityConfig : BcryptPasswordEncoder is being used ");
        return new BCryptPasswordEncoder();
    }

}
