package com.hackerrank.challenge.application.service;

import com.hackerrank.challenge.adapters.persistence.entity.OrderEntity;
import com.hackerrank.challenge.adapters.persistence.entity.ProductEntity;
import com.hackerrank.challenge.adapters.persistence.entity.QuestionEntity;
import com.hackerrank.challenge.adapters.persistence.entity.UserEntity;
import com.hackerrank.challenge.adapters.persistence.repository.SpringDataOrderRepository;
import com.hackerrank.challenge.adapters.persistence.repository.SpringDataProductRepository;
import com.hackerrank.challenge.adapters.persistence.repository.SpringDataQuestionRepository;
import com.hackerrank.challenge.adapters.persistence.repository.SpringDataUserRepository;
import com.hackerrank.challenge.adapters.security.CurrentUser;
import com.hackerrank.challenge.domain.model.OrderStatus;
import com.hackerrank.challenge.domain.model.QuestionState;
import com.hackerrank.challenge.domain.model.UserRole;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsService {
  private final SpringDataOrderRepository orders;
  private final SpringDataQuestionRepository questions;
  private final SpringDataProductRepository products;
  private final SpringDataUserRepository users;

  public AnalyticsService(SpringDataOrderRepository orders, SpringDataQuestionRepository questions,
      SpringDataProductRepository products, SpringDataUserRepository users) {
    this.orders = orders;
    this.questions = questions;
    this.products = products;
    this.users = users;
  }

  public SellerMetrics metrics(CurrentUser user) {
    requireSeller(user);
    List<OrderEntity> sellerOrders = orders.findAll().stream().filter(o -> o.getSellerId().equals(user.id())).toList();
    List<QuestionEntity> sellerQuestions = questions.findBySellerIdOrderByCreatedAtDesc(user.id());
    Instant weekAgo = Instant.now().minus(7, ChronoUnit.DAYS);
    Map<OrderStatus, Long> perStatus = sellerOrders.stream()
        .collect(Collectors.groupingBy(OrderEntity::getStatus, Collectors.counting()));
    long weeklyOrders = sellerOrders.stream().filter(o -> o.getCreatedAt().isAfter(weekAgo)).count();
    BigDecimal weeklyRevenue = sellerOrders.stream().filter(o -> o.getCreatedAt().isAfter(weekAgo))
        .map(OrderEntity::getTotalValue).reduce(BigDecimal.ZERO, BigDecimal::add);
    long backlog = sellerQuestions.stream().filter(q -> q.getState() != QuestionState.RESOLVED).count();
    double averageHours = sellerQuestions.stream().filter(q -> q.getResolvedAt() != null)
        .mapToLong(q -> Duration.between(q.getCreatedAt(), q.getResolvedAt()).toMinutes()).average().orElse(0) / 60D;
    List<ProductMetric> topProducts = products.findBySellerId(user.id()).stream()
        .sorted(Comparator.comparing(ProductEntity::getStock)).limit(5)
        .map(p -> new ProductMetric(p.getId(), p.getName(), p.getCategory(), p.getStock())).toList();
    return new SellerMetrics(weeklyOrders, weeklyRevenue, perStatus, topProducts, averageHours, backlog);
  }

  public List<SellerHealth> sellerHealth(CurrentUser user) {
    requireOps(user);
    return users.findAll().stream().filter(u -> u.getRole() == UserRole.SELLER).map(seller -> {
      long orderCount = orders.findAll().stream().filter(o -> o.getSellerId().equals(seller.getId())).count();
      long urgent = questions.findBySellerIdOrderByCreatedAtDesc(seller.getId()).stream()
          .filter(q -> q.getState() == QuestionState.OPEN && q.getPriority().ordinal() >= 1).count();
      String health = urgent > 0 && orderCount < 5 ? "LOW" : urgent > 0 ? "ATTENTION" : "HEALTHY";
      return new SellerHealth(seller.getId(), seller.getUsername(), orderCount, urgent, health);
    }).toList();
  }

  public List<OpsQuestion> openQuestions(CurrentUser user, String sort) {
    requireOps(user);
    Comparator<QuestionEntity> comparator = Comparator.comparing(QuestionEntity::getCreatedAt);
    if ("orderValue".equals(sort))
      comparator = Comparator.comparing(q -> orders.findById(q.getOrderId()).orElseThrow().getTotalValue());
    if ("category".equals(sort))
      comparator = Comparator.comparing(q -> q.getProductId() == null ? ""
          : products.findById(q.getProductId()).map(ProductEntity::getCategory).orElse(""));
    if ("keywords".equals(sort))
      comparator = Comparator.comparing(QuestionEntity::getPriority);
    return questions.findAll().stream().filter(q -> q.getState() == QuestionState.OPEN).sorted(comparator.reversed())
        .map(q -> {
          OrderEntity order = orders.findById(q.getOrderId()).orElseThrow();
          UserEntity seller = users.findById(q.getSellerId()).orElseThrow();
          return new OpsQuestion(q.getId(), q.getOrderId(), seller.getUsername(), q.getBody(), q.getPriority(),
              order.getTotalValue(), q.getCreatedAt());
        }).toList();
  }

  private void requireSeller(CurrentUser user) {
    if (user.role() != UserRole.SELLER)
      throw new ForbiddenException();
  }

  private void requireOps(CurrentUser user) {
    if (user.role() != UserRole.OPS_LEADERSHIP)
      throw new ForbiddenException();
  }

  public record SellerMetrics(long ordersLastWeek, BigDecimal revenueLastWeek, Map<OrderStatus, Long> ordersPerStatus,
      List<ProductMetric> topSellingProducts, double averageResponseHours, long unresolvedQuestionBacklog) {
  }

  public record ProductMetric(Long productId, String name, String category, int currentStock) {
  }

  public record SellerHealth(Long sellerId, String sellerName, long orderCount, long openPriorityQuestions,
      String health) {
  }

  public record OpsQuestion(Long questionId, Long orderId, String sellerName, String body, Object priority,
      BigDecimal orderValue, Instant waitingSince) {
  }

  public static class ForbiddenException extends RuntimeException {
  }
}