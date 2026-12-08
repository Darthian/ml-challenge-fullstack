package com.hackerrank.challenge.application.service;

import com.hackerrank.challenge.domain.model.Product;
import com.hackerrank.challenge.domain.port.out.ProductRepositoryPort;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
  private final ProductRepositoryPort productRepositoryPort;

  public ProductService(ProductRepositoryPort productRepositoryPort) {
    this.productRepositoryPort = productRepositoryPort;
  }

  public Product create(Product product) {
    return productRepositoryPort.save(product);
  }

  public Optional<Product> findById(Long id) {
    return productRepositoryPort.findById(id);
  }

  public List<Product> findBySeller(Long sellerId) {
    return productRepositoryPort.findBySellerId(sellerId);
  }

  public List<Product> findAll() {
    return productRepositoryPort.findAll();
  }

  public void delete(Long id) {
    productRepositoryPort.deleteById(id);
  }
}