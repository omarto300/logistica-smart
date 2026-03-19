package com.smart.processor.dataprocessor;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class AlertService {
  private final RabbitTemplate rabbitTemplate;
  private final        Tracer tracer;
  private static final Logger LOGGER = LoggerFactory.getLogger(AlertService.class.getName());

  public AlertService(RabbitTemplate rabbitTemplate, Tracer tracer) {
    this.rabbitTemplate = rabbitTemplate;
    this.tracer = tracer;
  }

  @CircuitBreaker(name = "rabbitAlerts",fallbackMethod = "fallbackEnvioAlerta")
  @Retry(name = "rabbitAlerts")
  public void enviarAlertaARabbit(String alerta) {
    Span span = tracer.nextSpan().name("notification.service.send");

    try (Tracer.SpanInScope ws = tracer.withSpan(span.start())) {
      span.tag("exchange", "alerts-exchange");
      span.tag("routing-key", "routing-key-alerts");
      LOGGER.info("Enviando alerta a RabbitMQ: {}", alerta);
      rabbitTemplate.convertAndSend("alerts-exchange", "routing-key-alerts", alerta);
      // RabbitTemplate además crea su propio span hijo "spring.rabbit.template" ✅
    } catch (AmqpException e) {
      span.tag("error", e.getMessage());
      LOGGER.error("Error enviando alerta a RabbitMQ: {}", alerta, e);
      throw e;
    } finally {
      span.end();
    }
  }

  private void fallbackEnvioAlerta(String alerta,Throwable throwable) {
    LOGGER.warn("Circuit breaker activo o reintentos agotados para alerta: {}", alerta);
    //Logica para guardar en base de datos y poder enviar de otra forma la alerta
  }
}
