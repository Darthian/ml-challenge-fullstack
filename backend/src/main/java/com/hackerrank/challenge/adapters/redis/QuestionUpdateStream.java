package com.hackerrank.challenge.adapters.redis;

import com.hackerrank.challenge.application.event.QuestionStateChangedEvent;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Component
public class QuestionUpdateStream {
  private final Map<Long, List<SseEmitter>> emittersBySeller = new ConcurrentHashMap<>();

  public SseEmitter connect(Long sellerId) {
    SseEmitter emitter = new SseEmitter(0L);
    List<SseEmitter> emitters = emittersBySeller.computeIfAbsent(sellerId, ignored -> new CopyOnWriteArrayList<>());
    emitters.add(emitter);
    emitter.onCompletion(() -> emitters.remove(emitter));
    emitter.onTimeout(() -> emitters.remove(emitter));
    return emitter;
  }

  public void publish(QuestionStateChangedEvent event) {
    for (SseEmitter emitter : emittersBySeller.getOrDefault(event.sellerId(), List.of())) {
      try {
        emitter.send(SseEmitter.event().name("question-state-changed").data(event));
      } catch (IOException exception) {
        emitter.completeWithError(exception);
        emittersBySeller.getOrDefault(event.sellerId(), List.of()).remove(emitter);
      }
    }
  }
}