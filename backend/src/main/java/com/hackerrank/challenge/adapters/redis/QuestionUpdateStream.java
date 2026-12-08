package com.hackerrank.challenge.adapters.redis;

import com.hackerrank.challenge.application.event.QuestionStateChangedEvent;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Component
public class QuestionUpdateStream {
  private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

  public SseEmitter connect() {
    SseEmitter emitter = new SseEmitter(0L);
    emitters.add(emitter);
    emitter.onCompletion(() -> emitters.remove(emitter));
    emitter.onTimeout(() -> emitters.remove(emitter));
    return emitter;
  }

  public void publish(QuestionStateChangedEvent event) {
    for (SseEmitter emitter : emitters) {
      try {
        emitter.send(SseEmitter.event().name("question-state-changed").data(event));
      } catch (IOException exception) {
        emitter.completeWithError(exception);
        emitters.remove(emitter);
      }
    }
  }
}