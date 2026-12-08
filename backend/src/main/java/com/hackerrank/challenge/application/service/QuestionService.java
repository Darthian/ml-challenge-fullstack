package com.hackerrank.challenge.application.service;

import com.hackerrank.challenge.adapters.persistence.entity.QuestionEntity;
import com.hackerrank.challenge.adapters.persistence.repository.SpringDataQuestionRepository;
import com.hackerrank.challenge.application.event.QuestionStateChangedEvent;
import com.hackerrank.challenge.adapters.security.CurrentUser;
import com.hackerrank.challenge.domain.model.QuestionState;
import java.time.Instant;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuestionService {
  private final SpringDataQuestionRepository questionRepository;
  private final ApplicationEventPublisher eventPublisher;

  public QuestionService(SpringDataQuestionRepository questionRepository, ApplicationEventPublisher eventPublisher) {
    this.questionRepository = questionRepository;
    this.eventPublisher = eventPublisher;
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
}