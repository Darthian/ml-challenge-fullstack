package com.hackerrank.challenge.domain.port.out;

import com.hackerrank.challenge.adapters.persistence.entity.QuestionEntity;

public interface PriorityNotificationPort {
  void notifyPriorityQuestion(QuestionEntity question);
}