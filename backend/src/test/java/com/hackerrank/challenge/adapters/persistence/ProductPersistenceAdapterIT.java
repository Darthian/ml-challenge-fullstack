package com.hackerrank.challenge.adapters.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.hackerrank.challenge.domain.model.Product;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ProductPersistenceAdapterIT {
  @Autowired
  private ProductPersistenceAdapter productPersistenceAdapter;

  @Test
  void savesAndFindsProduct() {
    Product saved = productPersistenceAdapter.save(
        new Product(null, 10L, "Test Product", "Tests", new BigDecimal("10.00"), 1, null));

    assertThat(productPersistenceAdapter.findById(saved.getId()))
        .map(Product::getId)
        .contains(saved.getId());
    assertThat(productPersistenceAdapter.findBySellerId(10L)).extracting(Product::getId).contains(saved.getId());
  }
}
