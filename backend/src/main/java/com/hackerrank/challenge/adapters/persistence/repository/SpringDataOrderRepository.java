package com.hackerrank.challenge.adapters.persistence.repository;

import com.hackerrank.challenge.adapters.persistence.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SpringDataOrderRepository
    extends JpaRepository<OrderEntity, Long>, JpaSpecificationExecutor<OrderEntity> {
}