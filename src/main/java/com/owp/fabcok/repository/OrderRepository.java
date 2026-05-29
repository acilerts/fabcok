package com.owp.fabcok.repository;

import com.owp.fabcok.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    //  Porudzbine sortirane po opadajucem datumu
    List<Order> findByUserIdOrderByCreatedDateTimeDesc(Long userId);

    //  Porudzbine u opsegu - za izvestaje
    List<Order> findByCreatedDateTimeBetween(LocalDateTime from, LocalDateTime to);
}
