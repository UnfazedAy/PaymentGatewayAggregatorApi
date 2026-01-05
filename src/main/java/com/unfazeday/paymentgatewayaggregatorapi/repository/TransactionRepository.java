package com.unfazeday.paymentgatewayaggregatorapi.repository;

import com.unfazeday.paymentgatewayaggregatorapi.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    Optional<Transaction> findByReference(String reference);
    Optional<Transaction> findByProviderReference(String providerReference);
    List<Transaction> findByUserId(UUID userId);
    List<Transaction> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
