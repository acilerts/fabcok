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
public class SetService {

    private final SetOrderRepository setOrderRepository;
    private final BoxShapeRepository boxShapeRepository;
    private final ProductRepository productRepository;

    public List<SetOrder> getUserSets(Long userId) {
        return setOrderRepository.findByUserId(userId);
    }

    public SetOrder getById(Long id) {
        return setOrderRepository.findById(id).orElseThrow();
    }

    @Transactional
    public SetOrder createSet(User user, Long boxShapeId, List<Long> productIds) {
        BoxShape boxShape = boxShapeRepository.findById(boxShapeId).orElseThrow();

        int totalSlots = boxShape.getRowCount() * boxShape.getColumnCount();
        if (productIds.size() != totalSlots) {
            throw new RuntimeException("Morate popuniti sve slotove u kutiji (" + totalSlots + ")");
        }

        double totalPrice = boxShape.getBasePrice();
        for (Long productId : productIds) {
            Product product = productRepository.findById(productId).orElseThrow();
            totalPrice += product.getPrice();
        }

        SetOrder setOrder = new SetOrder();
        setOrder.setUser(user);
        setOrder.setBoxShape(boxShape);
        setOrder.setProductIds(productIds);
        setOrder.setTotalPrice(totalPrice);
        setOrder.setCreatedDateTime(LocalDateTime.now());

        return setOrderRepository.save(setOrder);
    }
}