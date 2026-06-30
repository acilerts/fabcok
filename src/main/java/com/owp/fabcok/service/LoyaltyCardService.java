package com.owp.fabcok.service;

import com.owp.fabcok.model.LoyaltyCard;
import com.owp.fabcok.repository.LoyaltyCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LoyaltyCardService {
    private final LoyaltyCardRepository loyaltyCardRepository;

    public Optional<LoyaltyCard> getByUserId(Long userId) {
        return loyaltyCardRepository.findByUserId(userId);
    }
}
