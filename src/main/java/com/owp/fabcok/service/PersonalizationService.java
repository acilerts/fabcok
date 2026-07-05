package com.owp.fabcok.service;

import com.owp.fabcok.model.*;
import com.owp.fabcok.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonalizationService {

    private final PersonalizedOrderItemRepository personalizedOrderItemRepository;
    private final ProductRepository productRepository;
    private final AddonRepository addonRepository;
    private final PackagingRepository packagingRepository;

    @Transactional
    public PersonalizedOrderItem personalize(User user, Long productId,
                                             List<Long> addonIds, Long packagingId,
                                             String personalMessage) {
        Product product = productRepository.findById(productId).orElseThrow();

        List<Addon> addons = addonIds != null
                ? addonRepository.findAllById(addonIds)
                : List.of();

        Packaging packaging = packagingId != null
                ? packagingRepository.findById(packagingId).orElse(null)
                : null;

        double totalPrice = product.getPrice();
        totalPrice += addons.stream().mapToDouble(Addon::getPrice).sum();
        if (packaging != null) totalPrice += packaging.getPrice();

        PersonalizedOrderItem item = new PersonalizedOrderItem();
        item.setUser(user);
        item.setProduct(product);
        item.setAddons(addons);
        item.setPackaging(packaging);
        item.setPersonalMessage(personalMessage);
        item.setTotalPrice(totalPrice);

        return personalizedOrderItemRepository.save(item);
    }

    @Transactional
    public void addPersonalizedToCart(User user, Long productId,
                                      List<Long> addonIds, Long packagingId,
                                      String personalMessage,
                                      com.owp.fabcok.repository.CartItemRepository cartItemRepository) {
        personalize(user, productId, addonIds, packagingId, personalMessage);

        var existing = cartItemRepository.findByUserIdAndProductId(user.getId(), productId);
        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(item.getQuantity() + 1);
            cartItemRepository.save(item);
        } else {
            Product product = productRepository.findById(productId).orElseThrow();
            CartItem cartItem = new CartItem();
            cartItem.setUser(user);
            cartItem.setProduct(product);
            cartItem.setQuantity(1);
            cartItemRepository.save(cartItem);
        }
    }
}