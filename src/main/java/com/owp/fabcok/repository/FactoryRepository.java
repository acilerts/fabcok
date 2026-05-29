package com.owp.fabcok.repository;

import com.owp.fabcok.model.Factory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactoryRepository extends JpaRepository<Factory, Long> {
    List<Factory> findByNameContainingIgnoreCase(String name);
    boolean existsByPib(String pib);
}
