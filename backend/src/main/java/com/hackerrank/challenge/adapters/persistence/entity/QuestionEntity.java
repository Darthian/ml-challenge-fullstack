package com.hackerrank.challenge.adapters.persistence.entity;

import com.hackerrank.challenge.domain.model.QuestionState;
import com.hackerrank.challenge.domain.model.QuestionPriority;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "questions")
public class QuestionEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "seller_id", nullable = false)
  private Long sellerId;

  @Column(name = "order_id", nullable = false)
  private Long orderId;

  @Column(name = "product_id")
  private Long productId;

  @Column(nullable = false, length = 1000)
  private String body;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private QuestionState state;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private QuestionPriority priority;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;
  @Column(name = "resolved_at")
  private Instant resolvedAt;

  public Long getId() {
    return id;
  }

  public Long getSellerId() {
    return sellerId;
  }

  public Long getOrderId() {
    return orderId;
  }

  public Long getProductId() {
    return productId;
  }

  public String getBody() {
    return body;
  }

  public QuestionState getState() {
    return state;
  }

  public QuestionPriority getPriority() {
    return priority;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getResolvedAt() {
    return resolvedAt;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public void setSellerId(Long sellerId) {
    this.sellerId = sellerId;
  }

  public void setOrderId(Long orderId) {
    this.orderId = orderId;
  }

  public void setProductId(Long productId) {
    this.productId = productId;
  }

  public void setBody(String body) {
    this.body = body;
  }

  public void setState(QuestionState state) {
    this.state = state;
  }

  public void setPriority(QuestionPriority priority) {
    this.priority = priority;
  }

  public void setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
  }

  public void setResolvedAt(Instant resolvedAt) {
    this.resolvedAt = resolvedAt;
  }
}