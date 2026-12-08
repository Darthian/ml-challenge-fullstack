package com.hackerrank.challenge.application.service;

import com.hackerrank.challenge.domain.model.QuestionPriority;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class QuestionPriorityClassifier {
  public QuestionPriority classify(String body) {
    String text = body.toLowerCase(Locale.ROOT);
    if (contains(text, "fraud", "stolen", "chargeback", "payment failed", "legal"))
      return QuestionPriority.CRITICAL;
    if (contains(text, "refund", "urgent", "address", "missing", "damaged", "cancel"))
      return QuestionPriority.HIGH_PRIORITY;
    return QuestionPriority.NORMAL;
  }

  private boolean contains(String text, String... keywords) {
    for (String keyword : keywords)
      if (text.contains(keyword))
        return true;
    return false;
  }
}