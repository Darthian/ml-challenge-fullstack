package com.hackerrank.challenge.application.service;

import com.hackerrank.challenge.adapters.persistence.entity.QuestionEntity;
import com.hackerrank.challenge.adapters.persistence.repository.SpringDataQuestionRepository;
import com.hackerrank.challenge.application.event.QuestionStateChangedEvent;
import com.hackerrank.challenge.adapters.security.CurrentUser;
import com.hackerrank.challenge.domain.model.QuestionState;
import com.hackerrank.challenge.domain.model.QuestionPriority;
import com.hackerrank.challenge.domain.port.out.PriorityNotificationPort;
import com.hackerrank.challenge.adapters.persistence.repository.SpringDataOrderRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuestionService {
  private final SpringDataQuestionRepository questionRepository;
  private final ApplicationEventPublisher eventPublisher;
  private final SpringDataOrderRepository orderRepository;
  private final QuestionPriorityClassifier priorityClassifier;
  private final PriorityNotificationPort notificationPort;

  public QuestionService(SpringDataQuestionRepository questionRepository, ApplicationEventPublisher eventPublisher,
      SpringDataOrderRepository orderRepository, QuestionPriorityClassifier priorityClassifier,
      PriorityNotificationPort notificationPort) {
    this.questionRepository = questionRepository;
    this.eventPublisher = eventPublisher;
    this.orderRepository = orderRepository;
    this.priorityClassifier = priorityClassifier;
    this.notificationPort = notificationPort;
  }

  @Transactional
  public QuestionEntity create(Long orderId, Long productId, String body) {
    var order = orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
    QuestionEntity question = new QuestionEntity();
    question.setSellerId(order.getSellerId());
    question.setOrderId(orderId);
    question.setProductId(productId);
    question.setBody(body);
    question.setState(QuestionState.OPEN);
    question.setCreatedAt(Instant.now());
    question.setPriority(priorityClassifier.classify(body));
    QuestionEntity saved = questionRepository.save(question);
    if (saved.getPriority() != QuestionPriority.NORMAL)
      notificationPort.notifyPriorityQuestion(saved);
    return saved;
  }

  public List<QuestionEntity> findBySeller(CurrentUser user, Long sellerId) {
    requireSellerOwnership(user, sellerId);
    return questionRepository.findBySellerIdOrderByCreatedAtDesc(sellerId);
  }

  @Transactional
  public QuestionEntity updateState(CurrentUser user, Long questionId, QuestionState state) {
    QuestionEntity question = questionRepository.findById(questionId)
        .orElseThrow(() -> new QuestionNotFoundException(questionId));
    requireSellerOwnership(user, question.getSellerId());
    question.setState(state);
    question.setResolvedAt(state == QuestionState.RESOLVED ? Instant.now() : null);
    QuestionEntity updated = questionRepository.save(question);
    eventPublisher.publishEvent(new QuestionStateChangedEvent(
        updated.getId(), updated.getSellerId(), updated.getState(), Instant.now()));
    return updated;
  }

  private void requireSellerOwnership(CurrentUser user, Long sellerId) {
    if (!user.ownsSeller(sellerId))
      throw new SellerAccessDeniedException();
  }

  public static class QuestionNotFoundException extends RuntimeException {
    public QuestionNotFoundException(Long id) {
      super("Question " + id + " was not found");
    }
  }

  public static class SellerAccessDeniedException extends RuntimeException {
  }

  public static class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(Long id) {
      super("Order " + id + " was not found");
    }
  }
}