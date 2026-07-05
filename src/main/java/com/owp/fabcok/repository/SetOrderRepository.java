package com.owp.fabcok.repository;

import com.owp.fabcok.model.SetOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SetOrderRepository extends JpaRepository<SetOrder, Long> {
    List<SetOrder> findByUserId(Long userId);
}
