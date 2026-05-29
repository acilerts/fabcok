package com.owp.fabcok.repository;

import com.owp.fabcok.model.BoxShape;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BoxShapeRepository extends JpaRepository<BoxShape, Long> {
}
