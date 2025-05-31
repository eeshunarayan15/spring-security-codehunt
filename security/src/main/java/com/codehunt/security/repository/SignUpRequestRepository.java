package com.codehunt.security.repository;

import com.codehunt.security.entities.SignUpRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface SignUpRequestRepository extends JpaRepository<SignUpRequest, String> {
    Optional<SignUpRequest> findByEmailId(String emailId);
}
