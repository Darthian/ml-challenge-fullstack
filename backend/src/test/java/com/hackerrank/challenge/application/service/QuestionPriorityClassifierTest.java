package com.hackerrank.challenge.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.hackerrank.challenge.domain.model.QuestionPriority;
import org.junit.jupiter.api.Test;

class QuestionPriorityClassifierTest {
  private final QuestionPriorityClassifier classifier = new QuestionPriorityClassifier();

  @Test
  void marksFraudReportsAsCritical() {
    assertThat(classifier.classify("I believe this is a fraud charge")).isEqualTo(QuestionPriority.CRITICAL);
  }

  @Test
  void marksAddressChangesAsHighPriority() {
    assertThat(classifier.classify("Please change my delivery address")).isEqualTo(QuestionPriority.HIGH_PRIORITY);
  }

  @Test
  void leavesRoutineQuestionsNormal() {
    assertThat(classifier.classify("When will my order arrive?")).isEqualTo(QuestionPriority.NORMAL);
  }
}