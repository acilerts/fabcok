package com.owp.fabcok.repository;

import com.owp.fabcok.model.LoyaltyCardRequest;
import com.owp.fabcok.model.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoyaltyCardRequestRepository extends JpaRepository<LoyaltyCardRequest, Long> {
    List<LoyaltyCardRequest> findByStatus(Status status);
    Optional<LoyaltyCardRequest> findByUserIdAndStatus(Long userId, Status status);
    boolean existsByUserIdAndStatus(Long userId, Status status);
}
