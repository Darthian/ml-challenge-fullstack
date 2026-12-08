package com.hackerrank.challenge.adapters.persistence.repository;

import com.hackerrank.challenge.adapters.persistence.entity.ProductEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataProductRepository extends JpaRepository<ProductEntity, Long> {
  List<ProductEntity> findBySellerId(Long sellerId);
}