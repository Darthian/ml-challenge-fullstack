package com.hackerrank.challenge.domain.port.out;

import com.hackerrank.challenge.domain.model.Product;
import java.util.List;
import java.util.Optional;

public interface ProductRepositoryPort {
  Product save(Product product);

  Optional<Product> findById(Long id);

  List<Product> findBySellerId(Long sellerId);

  List<Product> findAll();

  void deleteById(Long id);
}