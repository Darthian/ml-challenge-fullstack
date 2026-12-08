package com.hackerrank.challenge.adapters.persistence;

import com.hackerrank.challenge.adapters.persistence.entity.ProductEntity;
import com.hackerrank.challenge.adapters.persistence.mapper.ProductEntityMapper;
import com.hackerrank.challenge.adapters.persistence.repository.SpringDataProductRepository;
import com.hackerrank.challenge.domain.model.Product;
import com.hackerrank.challenge.domain.port.out.ProductRepositoryPort;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class ProductPersistenceAdapter implements ProductRepositoryPort {
  private final SpringDataProductRepository springDataProductRepository;

  public ProductPersistenceAdapter(SpringDataProductRepository springDataProductRepository) {
    this.springDataProductRepository = springDataProductRepository;
  }

  @Override
  public Product save(Product product) {
    ProductEntity saved = springDataProductRepository.save(ProductEntityMapper.toEntity(product));
    return ProductEntityMapper.toDomain(saved);
  }

  @Override
  public Optional<Product> findById(Long id) {
    return springDataProductRepository.findById(id).map(ProductEntityMapper::toDomain);
  }

  @Override
  public List<Product> findBySellerId(Long sellerId) {
    return springDataProductRepository.findBySellerId(sellerId).stream()
        .map(ProductEntityMapper::toDomain)
        .collect(Collectors.toList());
  }

  @Override
  public List<Product> findAll() {
    return springDataProductRepository.findAll().stream()
        .map(ProductEntityMapper::toDomain)
        .collect(Collectors.toList());
  }

  @Override
  public void deleteById(Long id) {
    springDataProductRepository.deleteById(id);
  }
}