package com.hackerrank.challenge.adapters.persistence.mapper;

import com.hackerrank.challenge.adapters.persistence.entity.ProductEntity;
import com.hackerrank.challenge.domain.model.Product;

public final class ProductEntityMapper {
  private ProductEntityMapper() {
  }

  public static ProductEntity toEntity(Product product) {
    ProductEntity entity = new ProductEntity();
    entity.setId(product.getId());
    entity.setSellerId(product.getSellerId());
    entity.setName(product.getName());
    entity.setCategory(product.getCategory());
    entity.setPrice(product.getPrice());
    entity.setStock(product.getStock());
    entity.setImageUrl(product.getImageUrl());
    return entity;
  }

  public static Product toDomain(ProductEntity entity) {
    return new Product(entity.getId(), entity.getSellerId(), entity.getName(), entity.getCategory(),
        entity.getPrice(), entity.getStock(), entity.getImageUrl());
  }
}