package com.hackerrank.challenge.application.service;

import com.hackerrank.challenge.adapters.persistence.entity.OrderEntity;
import com.hackerrank.challenge.adapters.persistence.repository.SpringDataOrderRepository;
import com.hackerrank.challenge.adapters.security.CurrentUser;
import com.hackerrank.challenge.domain.model.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
  private final SpringDataOrderRepository orderRepository;

  public OrderService(SpringDataOrderRepository orderRepository) {
    this.orderRepository = orderRepository;
  }

  public List<OrderEntity> findRecentForSeller(CurrentUser user, OrderStatus status, LocalDate createdOn,
      String buyerId) {
    if (user.role() != com.hackerrank.challenge.domain.model.UserRole.SELLER) {
      throw new SellerAccessDeniedException();
    }
    Specification<OrderEntity> specification = (root, query, builder) -> builder.equal(root.get("sellerId"), user.id());
    if (status != null)
      specification = specification.and((root, query, builder) -> builder.equal(root.get("status"), status));
    if (buyerId != null && !buyerId.isBlank())
      specification = specification.and(
          (root, query, builder) -> builder.equal(root.get("buyerId"), buyerId));
    if (createdOn != null) {
      Instant start = createdOn.atStartOfDay().toInstant(ZoneOffset.UTC);
      Instant end = createdOn.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
      specification = specification.and((root, query, builder) -> builder.between(root.get("createdAt"), start, end));
    }
    return orderRepository.findAll(specification, org.springframework.data.domain.Sort.by(
        org.springframework.data.domain.Sort.Direction.DESC, "createdAt"));
  }

  public OrderEntity createForSeller(CurrentUser user, String buyerId, String buyerAddress, OrderStatus status,
      BigDecimal totalValue) {
    if (user.role() != com.hackerrank.challenge.domain.model.UserRole.SELLER) {
      throw new SellerAccessDeniedException();
    }
    OrderEntity order = new OrderEntity();
    order.setSellerId(user.id());
    order.setBuyerId(buyerId);
    order.setBuyerAddress(buyerAddress);
    order.setStatus(status);
    order.setTotalValue(totalValue);
    order.setCreatedAt(Instant.now());
    return orderRepository.save(order);
  }

  public static class SellerAccessDeniedException extends RuntimeException {
  }
}