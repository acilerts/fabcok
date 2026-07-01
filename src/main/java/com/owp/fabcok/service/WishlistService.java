package com.owp.fabcok.service;

import com.owp.fabcok.model.User;
import com.owp.fabcok.model.WishlistItem;
import com.owp.fabcok.repository.ProductRepository;
import com.owp.fabcok.repository.WishlistItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistService {
    private final WishlistItemRepository wishlistItemRepository;
    private final ProductRepository productRepository;

    public List<WishlistItem> getWishlist(Long userId) {
        return wishlistItemRepository.findByUserId(userId);
    }

    @Transactional
    public void addToWishlist(User user, Long productId) {
        if (wishlistItemRepository.existsByUserIdAndProductId(user.getId(), productId)) {
            return;
        }

        var product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Proizvod nije pronadjen"));

        WishlistItem item = new WishlistItem();
        item.setUser(user);
        item.setProduct(product);
        wishlistItemRepository.save(item);
    }

    @Transactional
    public void removeFromWishlist(User user, Long wishlistItemId) {
        WishlistItem item = wishlistItemRepository.findById(wishlistItemId)
                .orElseThrow(() -> new RuntimeException("Stavka nije pronadjena"));

        if (!item.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Nemate pristup ovoj stavci");
        }

        wishlistItemRepository.delete(item);
    }

}
