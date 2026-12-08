package com.hackerrank.challenge.adapters.web;

import com.hackerrank.challenge.adapters.persistence.entity.QuestionEntity;
import com.hackerrank.challenge.adapters.redis.QuestionUpdateStream;
import com.hackerrank.challenge.application.service.QuestionService;
import com.hackerrank.challenge.adapters.security.CurrentUser;
import com.hackerrank.challenge.domain.model.QuestionState;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "${frontend.origin:http://localhost:3000}")
public class QuestionController {
  private final QuestionService questionService;
  private final QuestionUpdateStream updateStream;

  public QuestionController(QuestionService questionService, QuestionUpdateStream updateStream) {
    this.questionService = questionService;
    this.updateStream = updateStream;
  }

  @GetMapping("/bff/sellers/{sellerId}/questions")
  public List<QuestionResponse> sellerQuestions(@AuthenticationPrincipal CurrentUser user,
      @PathVariable Long sellerId) {
    return questionService.findBySeller(user, sellerId).stream().map(QuestionResponse::from).toList();
  }

  @GetMapping(value = "/bff/question-events", produces = "text/event-stream")
  public SseEmitter questionEvents(@AuthenticationPrincipal CurrentUser user) {
    if (user.role() != com.hackerrank.challenge.domain.model.UserRole.SELLER)
      throw new QuestionService.SellerAccessDeniedException();
    return updateStream.connect(user.id());
  }

  @PatchMapping("/questions/{questionId}/state")
  public QuestionResponse updateState(@AuthenticationPrincipal CurrentUser user, @PathVariable Long questionId,
      @Valid @RequestBody UpdateQuestionStateRequest request) {
    return QuestionResponse.from(questionService.updateState(user, questionId, request.state()));
  }

  @ExceptionHandler(QuestionService.QuestionNotFoundException.class)
  ResponseEntity<ApiError> questionNotFound(QuestionService.QuestionNotFoundException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(exception.getMessage()));
  }

  @ExceptionHandler(QuestionService.SellerAccessDeniedException.class)
  ResponseEntity<Void> sellerAccessDenied() {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
  }

  public record UpdateQuestionStateRequest(@NotNull QuestionState state) {
  }

  public record QuestionResponse(Long id, Long sellerId, Long orderId, String body, QuestionState state,
      Instant createdAt) {
    static QuestionResponse from(QuestionEntity question) {
      return new QuestionResponse(question.getId(), question.getSellerId(), question.getOrderId(), question.getBody(),
          question.getState(), question.getCreatedAt());
    }
  }

  public record ApiError(String message) {
  }
}