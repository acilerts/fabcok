package com.owp.fabcok.repository;

import com.owp.fabcok.model.PersonalizedOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PersonalizedOrderItemRepository extends JpaRepository<PersonalizedOrderItem, Long> {
    List<PersonalizedOrderItem> findByUserId(Long userId);
}
