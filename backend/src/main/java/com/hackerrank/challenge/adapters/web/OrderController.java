package com.hackerrank.challenge.adapters.web;

import com.hackerrank.challenge.adapters.persistence.entity.OrderEntity;
import com.hackerrank.challenge.adapters.security.CurrentUser;
import com.hackerrank.challenge.application.service.OrderService;
import com.hackerrank.challenge.domain.model.OrderStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/seller/orders")
public class OrderController {
  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @GetMapping
  public List<OrderResponse> recentOrders(@AuthenticationPrincipal CurrentUser user,
      @RequestParam(required = false) OrderStatus status,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdOn,
      @RequestParam(required = false) String buyerId) {
    return orderService.findRecentForSeller(user, status, createdOn, buyerId).stream().map(OrderResponse::from)
        .toList();
  }

  @PostMapping
  public ResponseEntity<OrderResponse> createOrder(@AuthenticationPrincipal CurrentUser user,
      @Valid @RequestBody CreateOrderRequest request) {
    OrderEntity order = orderService.createForSeller(user, request.buyerId(), request.buyerAddress(), request.status(),
        request.totalValue());
    return ResponseEntity.status(HttpStatus.CREATED).body(OrderResponse.from(order));
  }

  @ExceptionHandler(OrderService.SellerAccessDeniedException.class)
  ResponseEntity<Void> sellerAccessRequired() {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
  }

  public record CreateOrderRequest(@NotBlank String buyerId, @NotBlank String buyerAddress, @NotNull OrderStatus status,
      @NotNull @DecimalMin(value = "0.01") BigDecimal totalValue) {
  }

  public record OrderResponse(Long id, String buyerId, String buyerAddress, OrderStatus status, BigDecimal totalValue,
      Instant createdAt) {
    static OrderResponse from(OrderEntity order) {
      return new OrderResponse(order.getId(), order.getBuyerId(), order.getBuyerAddress(), order.getStatus(),
          order.getTotalValue(), order.getCreatedAt());
    }
  }
}