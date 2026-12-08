package com.hackerrank.challenge.adapters.persistence.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.hackerrank.challenge.adapters.persistence.entity.ProductEntity;
import com.hackerrank.challenge.domain.model.Product;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ProductEntityMapperTest {
  @Test
  void mapsDomainProductToEntityAndBack() {
    Product product = new Product(5L, 2L, "Mouse", "Electronics", new BigDecimal("19.99"), 10, "image.jpg");

    ProductEntity entity = ProductEntityMapper.toEntity(product);
    Product mapped = ProductEntityMapper.toDomain(entity);

    assertThat(mapped.getId()).isEqualTo(5L);
    assertThat(mapped.getSellerId()).isEqualTo(2L);
    assertThat(mapped.getName()).isEqualTo("Mouse");
    assertThat(mapped.getPrice()).isEqualByComparingTo("19.99");
  }
}
