package com.smart.edgeingestor;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

@Component
public class MqttToKafkaConfig {

  private final Logger log = LoggerFactory.getLogger(MqttToKafkaConfig.class);
  @Autowired
  private       KafkaTemplate<String, String> kafkaTemplate;

  @Autowired
  private ObservationRegistry observationRegistry;

  @Autowired
  private Tracer tracer;

  @ServiceActivator(inputChannel = "mqttInputChannel")
  public void handleMessage(Message<?> message) {
    Observation.createNotStarted("mqtt.message.received", observationRegistry)
        .lowCardinalityKeyValue("channel", "mqttInputChannel")
        .observe(() -> {
          log.info("Dato recibido de MQTT: {}", message.getPayload());
          sendToKafka("temp:" + message.getPayload());
        });
  }

  private void sendToKafka(String payload) {
    // nextSpan() hereda automáticamente el contexto activo (mqtt.message.received)
    Span span = tracer.nextSpan().name("kafka.producer.send");

    try (Tracer.SpanInScope ws = tracer.withSpan(span.start())) {
      span.tag("kafka.topic", "sensor-data");
      span.tag("message", payload);
      this.kafkaTemplate.send("sensor-data", payload);
      span.event("mensaje enviado");
    } catch (Exception e) {
      span.tag("error", e.getMessage());
      throw e; // ← relanza para que el span padre también lo registre
    } finally {
      span.end();
    }
  }
}
