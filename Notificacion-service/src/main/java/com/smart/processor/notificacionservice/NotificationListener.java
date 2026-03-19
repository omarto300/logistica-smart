package com.smart.processor.notificacionservice;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {
  private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);
  private final        Tracer tracer;

  public NotificationListener(Tracer tracer) {
    this.tracer = tracer;
  }

  @RabbitListener(queues = "alerts-queue")
  public void handleAlert(String message) {
    Span span = tracer.nextSpan().name("rabbit.message.received");
    try (Tracer.SpanInScope ws = tracer.withSpan(span.start())) {
      span.tag("rabbit.queue", "alerts-queue");
      span.tag("rabbit.message", message);
      // En una app real, aquí deserializarías el JSON
      log.info("Sending message: {}", message);
      log.info("------------------------------------------------");
      log.info("🚨 NOTIFICACIÓN CRÍTICA RECIBIDA 🚨");
      log.info("MENSAJE: {}", message);
      log.info("ACCIÓN: Enviando alerta al equipo de logística...");
      log.info("------------------------------------------------");
      span.event("alerta enviada");
      // Aquí podrías llamar a una interfaz de correo o SMS
    }
    catch (Exception e) {
      span.tag("rabbit.error", e.getMessage());
      log.error("Sending message: {}", e.getMessage());
    }
    finally {
      span.end();
    }

  }
}
