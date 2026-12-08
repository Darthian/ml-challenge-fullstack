package com.hackerrank.challenge.domain.model;

import java.math.BigDecimal;

public class Product {
  private Long id;
  private Long sellerId;
  private String name;
  private String category;
  private BigDecimal price;
  private Integer stock;
  private String imageUrl;

  public Product() {
  }

  public Product(Long id, Long sellerId, String name, String category, BigDecimal price, Integer stock,
      String imageUrl) {
    this.id = id;
    this.sellerId = sellerId;
    this.name = name;
    this.category = category;
    this.price = price;
    this.stock = stock;
    this.imageUrl = imageUrl;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getSellerId() {
    return sellerId;
  }

  public void setSellerId(Long sellerId) {
    this.sellerId = sellerId;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getCategory() {
    return category;
  }

  public void setCategory(String category) {
    this.category = category;
  }

  public BigDecimal getPrice() {
    return price;
  }

  public void setPrice(BigDecimal price) {
    this.price = price;
  }

  public Integer getStock() {
    return stock;
  }

  public void setStock(Integer stock) {
    this.stock = stock;
  }

  public String getImageUrl() {
    return imageUrl;
  }

  public void setImageUrl(String imageUrl) {
    this.imageUrl = imageUrl;
  }
}