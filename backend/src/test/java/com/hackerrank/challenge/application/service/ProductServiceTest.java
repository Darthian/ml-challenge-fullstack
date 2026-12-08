package com.hackerrank.challenge.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hackerrank.challenge.domain.model.Product;
import com.hackerrank.challenge.domain.port.out.ProductRepositoryPort;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
  @Mock
  private ProductRepositoryPort productRepositoryPort;

  @InjectMocks
  private ProductService productService;

  @Test
  void createsProductThroughPort() {
    Product product = new Product(null, 1L, "Mouse", "Electronics", new BigDecimal("19.99"), 2, null);
    when(productRepositoryPort.save(product)).thenReturn(product);

    assertThat(productService.create(product)).isSameAs(product);
    verify(productRepositoryPort).save(product);
  }

  @Test
  void findsProductThroughPort() {
    Product product = new Product(1L, 1L, "Mouse", "Electronics", new BigDecimal("19.99"), 2, null);
    when(productRepositoryPort.findById(1L)).thenReturn(Optional.of(product));

    assertThat(productService.findById(1L)).contains(product);
  }
}
