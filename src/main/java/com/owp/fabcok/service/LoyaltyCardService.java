package com.owp.fabcok.service;

import com.owp.fabcok.model.LoyaltyCard;
import com.owp.fabcok.model.LoyaltyCardRequest;
import com.owp.fabcok.model.User;
import com.owp.fabcok.model.enums.Status;
import com.owp.fabcok.repository.LoyaltyCardRepository;
import com.owp.fabcok.repository.LoyaltyCardRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LoyaltyCardService {
    private final LoyaltyCardRepository loyaltyCardRepository;
    private final LoyaltyCardRequestRepository loyaltyCardRequestRepository;

    public Optional<LoyaltyCard> getByUserId(Long userId) {
        return loyaltyCardRepository.findByUserId(userId);
    }

    public boolean hasCard(Long userId) {
        return loyaltyCardRepository.existsByUserId(userId);
    }

    public boolean hasPendingRequest(Long userId) {
        return loyaltyCardRequestRepository.existsByUserIdAndStatus(userId, Status.PENDING);
    }

    @Transactional
    public void sendRequest(User user) {
        if (hasCard(user.getId())) {
            throw new RuntimeException("Vec posedujete loyalty karticu");
        }

        if (hasPendingRequest(user.getId())) {
            throw new RuntimeException("Vec imate aktivan zahtev koji ceka obradu");
        }

        LoyaltyCardRequest request = new LoyaltyCardRequest();
        request.setUser(user);
        request.setRequestDateTime(LocalDateTime.now());
        request.setStatus(Status.PENDING);
        loyaltyCardRequestRepository.save(request);
    }

    public List<LoyaltyCardRequest> getPendingRequests() {
        return loyaltyCardRequestRepository.findByStatus(Status.PENDING);
    }

    @Transactional
    public void approveRequest(Long requestId) {
        LoyaltyCardRequest request = loyaltyCardRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Zahtev nije pronadjen"));

        request.setStatus(Status.APPROVED);
        loyaltyCardRequestRepository.save(request);

        LoyaltyCard card = new LoyaltyCard();
        card.setUser(request.getUser());
        card.setPoints(5);
        card.setDiscountPercent(0.0);
        loyaltyCardRepository.save(card);
    }

    @Transactional
    public void rejectRequest(Long requestId) {
        LoyaltyCardRequest request = loyaltyCardRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Nije pronadjen"));
        request.setStatus(Status.REJECTED);
        loyaltyCardRequestRepository.save(request);
    }

}
