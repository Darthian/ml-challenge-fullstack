package com.hackerrank.challenge.adapters.redis;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

@Configuration
@ConditionalOnProperty(name = "question-updates.redis-subscription-enabled", havingValue = "true")
public class RedisPubSubConfiguration {
  @Bean
  RedisMessageListenerContainer questionUpdateListenerContainer(
      RedisConnectionFactory connectionFactory, QuestionUpdateSubscriber subscriber) {
    RedisMessageListenerContainer container = new RedisMessageListenerContainer();
    container.setConnectionFactory(connectionFactory);
    container.addMessageListener(subscriber, new PatternTopic(QuestionUpdatePublisher.CHANNEL));
    return container;
  }
}