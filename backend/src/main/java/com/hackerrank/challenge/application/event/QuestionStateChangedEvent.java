package com.hackerrank.challenge.application.event;

import com.hackerrank.challenge.domain.model.QuestionState;
import java.time.Instant;

public record QuestionStateChangedEvent(Long questionId, Long sellerId, QuestionState state, Instant changedAt) {
}