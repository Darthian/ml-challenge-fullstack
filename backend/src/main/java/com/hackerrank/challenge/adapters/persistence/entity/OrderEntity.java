package com.hackerrank.challenge.adapters.persistence.entity;

import com.hackerrank.challenge.domain.model.OrderStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.math.BigDecimal;

@Entity
@Table(name = "seller_orders")
public class OrderEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(name = "seller_id", nullable = false)
  private Long sellerId;
  @Column(name = "buyer_id", nullable = false)
  private String buyerId;
  @Column(name = "buyer_address", nullable = false, length = 500)
  private String buyerAddress;
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private OrderStatus status;
  @Column(name = "created_at", nullable = false)
  private Instant createdAt;
  @Column(name = "total_value", nullable = false)
  private BigDecimal totalValue;

  public Long getId() {
    return id;
  }

  public Long getSellerId() {
    return sellerId;
  }

  public String getBuyerId() {
    return buyerId;
  }

  public String getBuyerAddress() {
    return buyerAddress;
  }

  public OrderStatus getStatus() {
    return status;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public BigDecimal getTotalValue() {
    return totalValue;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public void setSellerId(Long sellerId) {
    this.sellerId = sellerId;
  }

  public void setBuyerId(String buyerId) {
    this.buyerId = buyerId;
  }

  public void setBuyerAddress(String buyerAddress) {
    this.buyerAddress = buyerAddress;
  }

  public void setStatus(OrderStatus status) {
    this.status = status;
  }

  public void setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
  }

  public void setTotalValue(BigDecimal totalValue) {
    this.totalValue = totalValue;
  }
}