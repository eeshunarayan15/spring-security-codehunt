package com.codehunt.security.entities;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignUpRequest {
    @Id
    private String emailId;
    private String password;
    private String name;
    private String number;
    // Changed to Set<String> to support multiple roles

    @ElementCollection//tells jpa to store a collection of roles for each user
    private java.util.Set<String> roles;//allows multipel roles per user
}
