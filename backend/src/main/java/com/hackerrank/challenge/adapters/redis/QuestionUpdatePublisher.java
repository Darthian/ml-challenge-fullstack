package com.hackerrank.challenge.adapters.redis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackerrank.challenge.application.event.QuestionStateChangedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class QuestionUpdatePublisher {
  public static final String CHANNEL = "question-state-updates";
  private static final Logger LOGGER = LoggerFactory.getLogger(QuestionUpdatePublisher.class);
  private final StringRedisTemplate redisTemplate;
  private final ObjectMapper objectMapper;

  public QuestionUpdatePublisher(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
    this.redisTemplate = redisTemplate;
    this.objectMapper = objectMapper;
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void publishAfterCommit(QuestionStateChangedEvent event) {
    try {
      redisTemplate.convertAndSend(CHANNEL, objectMapper.writeValueAsString(event));
    } catch (JsonProcessingException | DataAccessException exception) {
      LOGGER.warn("Question update was committed but could not be published to Redis", exception);
    }
  }
}