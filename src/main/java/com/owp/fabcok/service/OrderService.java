package com.owp.fabcok.service;

import com.owp.fabcok.model.*;
import com.owp.fabcok.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final LoyaltyCardRepository loyaltyCardRepository;
    private final ProductService productService;

    public List<Order> getUserOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedDateTimeDesc(userId);
    }

    public List<Order> getOrdersInRange(LocalDateTime from, LocalDateTime to) {
        return orderRepository.findByCreatedDateTimeBetween(from, to);
    }

    public Order getById(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Porudzbina nije pronadjena"));
    }

    @Transactional
    public Order checkout(User user, int pointsToUse) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(user.getId());

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Korpa je prazna");
        }

        if (pointsToUse < 0 || pointsToUse > 10) {
            throw new RuntimeException("Broj iskoriscenih bodova mora biti izmedju 0 i 10");
        }

        LoyaltyCard loyaltyCard = loyaltyCardRepository.findByUserId(user.getId()).orElse(null);
        if (pointsToUse > 0) {
            if (loyaltyCard == null || loyaltyCard.getPoints() < pointsToUse) {
                throw  new RuntimeException("Nemate dovoljno bodova");
            }
        }

        for (CartItem item : cartItems) {
            Product product = item.getProduct();

            if (product.getStockQuantity() < item.getQuantity()) {
                throw  new RuntimeException("Nema dovoljno proizvoda na stanju: " + product.getName());
            }
        }

        Order order = new Order();
        order.setUser(user);
        order.setCreatedDateTime(LocalDateTime.now());
        order.setPointsUsed(pointsToUse);
        order.setTotalPrice(0.0);

        double totalBeforeDiscount = 0;

        order = orderRepository.save(order);

        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            double effectivePrice = productService.getEffectivePrice(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPricePerItem(effectivePrice);
            orderItemRepository.save(orderItem);

            totalBeforeDiscount += effectivePrice * item.getQuantity();

            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);
        }

        double discountPercent = pointsToUse * 5.0;
        double totalAfterDiscount = totalBeforeDiscount * (1 - discountPercent / 100);
        order.setTotalPrice(totalAfterDiscount);
        orderRepository.save(order);

        if (loyaltyCard != null) {
            int newPoints = loyaltyCard.getPoints() - pointsToUse;
            int earnedPoints = (int) (totalAfterDiscount / 5000);
            loyaltyCard.setPoints(newPoints + earnedPoints);
            loyaltyCardRepository.save(loyaltyCard);
        }

        cartItemRepository.deleteByUserId(user.getId());

        return order;

    }

}
