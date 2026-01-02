package com.unfazeday.paymentgatewayaggregatorapi.repository;

import com.unfazeday.paymentgatewayaggregatorapi.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    Optional<User> findByApiKey(UUID apiKey);
}
