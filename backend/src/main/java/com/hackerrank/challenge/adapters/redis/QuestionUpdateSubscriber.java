package com.hackerrank.challenge.adapters.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackerrank.challenge.application.event.QuestionStateChangedEvent;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

@Component
public class QuestionUpdateSubscriber implements MessageListener {
  private static final Logger LOGGER = LoggerFactory.getLogger(QuestionUpdateSubscriber.class);
  private final ObjectMapper objectMapper;
  private final QuestionUpdateStream updateStream;

  public QuestionUpdateSubscriber(ObjectMapper objectMapper, QuestionUpdateStream updateStream) {
    this.objectMapper = objectMapper;
    this.updateStream = updateStream;
  }

  @Override
  public void onMessage(Message message, byte[] pattern) {
    try {
      QuestionStateChangedEvent event = objectMapper.readValue(
          new String(message.getBody(), StandardCharsets.UTF_8), QuestionStateChangedEvent.class);
      updateStream.publish(event);
    } catch (Exception exception) {
      LOGGER.warn("Unable to process Redis question-state update", exception);
    }
  }
}