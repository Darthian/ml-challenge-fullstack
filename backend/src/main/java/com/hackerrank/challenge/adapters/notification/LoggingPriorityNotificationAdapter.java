package com.hackerrank.challenge.adapters.notification;

import com.hackerrank.challenge.adapters.persistence.entity.QuestionEntity;
import com.hackerrank.challenge.domain.port.out.PriorityNotificationPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingPriorityNotificationAdapter implements PriorityNotificationPort {
  private static final Logger LOGGER = LoggerFactory.getLogger(LoggingPriorityNotificationAdapter.class);

  @Override
  public void notifyPriorityQuestion(QuestionEntity question) {
    LOGGER.warn("Priority question notification: questionId={}, sellerId={}, orderId={}, priority={}",
        question.getId(), question.getSellerId(), question.getOrderId(), question.getPriority());
  }
}