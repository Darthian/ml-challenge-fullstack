package com.hackerrank.challenge.adapters.web;

import com.hackerrank.challenge.adapters.security.CurrentUser;
import com.hackerrank.challenge.application.service.AnalyticsService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AnalyticsController {
  private final AnalyticsService analytics;

  public AnalyticsController(AnalyticsService analytics) {
    this.analytics = analytics;
  }

  @GetMapping("/seller/metrics")
  public AnalyticsService.SellerMetrics sellerMetrics(@AuthenticationPrincipal CurrentUser user) {
    return analytics.metrics(user);
  }

  @GetMapping("/seller/metrics/orders-per-status")
  public Object ordersPerStatus(@AuthenticationPrincipal CurrentUser user) {
    return analytics.metrics(user).ordersPerStatus();
  }

  @GetMapping("/seller/metrics/top-selling-products")
  public Object topProducts(@AuthenticationPrincipal CurrentUser user) {
    return analytics.metrics(user).topSellingProducts();
  }

  @GetMapping("/seller/metrics/average-response-time")
  public Object responseTime(@AuthenticationPrincipal CurrentUser user) {
    return java.util.Map.of("averageResponseHours", analytics.metrics(user).averageResponseHours());
  }

  @GetMapping("/seller/metrics/revenue-trend")
  public Object revenueTrend(@AuthenticationPrincipal CurrentUser user) {
    return java.util.Map.of("revenueLastWeek", analytics.metrics(user).revenueLastWeek());
  }

  @GetMapping("/seller/metrics/unresolved-questions")
  public Object unresolved(@AuthenticationPrincipal CurrentUser user) {
    return java.util.Map.of("unresolvedQuestionBacklog", analytics.metrics(user).unresolvedQuestionBacklog());
  }

  @GetMapping("/ops/sellers/health")
  public List<AnalyticsService.SellerHealth> sellerHealth(@AuthenticationPrincipal CurrentUser user) {
    return analytics.sellerHealth(user);
  }

  @GetMapping("/ops/open-questions")
  public List<AnalyticsService.OpsQuestion> openQuestions(@AuthenticationPrincipal CurrentUser user,
      @RequestParam(defaultValue = "timeWaiting") String sort) {
    return analytics.openQuestions(user, sort);
  }

  @ExceptionHandler(AnalyticsService.ForbiddenException.class)
  ResponseEntity<Void> forbidden() {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
  }
}