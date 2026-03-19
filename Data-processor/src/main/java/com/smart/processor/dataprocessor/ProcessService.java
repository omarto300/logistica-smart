package com.smart.processor.dataprocessor;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ProcessService {

  private static final Logger LOGGER = LoggerFactory.getLogger(ProcessService.class);

  private final Tracer              tracer;
  private final AlertService alertService;

  public ProcessService(Tracer tracer, AlertService alertService) {
    this.tracer              = tracer;
    this.alertService       = alertService;
  }

  @KafkaListener(topics = "sensor-data", groupId = "processor-group")
  public void process(ConsumerRecord<String, String> record) {

    // spring-kafka ya restauró el traceId del header automáticamente ✅
    // solo necesitas crear el span hijo con nextSpan()
    Span span = tracer.nextSpan().name("kafka.message.received");

    try (Tracer.SpanInScope ws = tracer.withSpan(span.start())) {
      span.tag("kafka.topic", "sensor-data");
      span.tag("kafka.group", "processor-group");
      span.tag("record",record.toString());

      String message = record.value();
      LOGGER.info("Procesando dato de kafka: {}", message);

      if (message.contains("temp") && extraerTemperatura(message) > -2.0) {
        alertService.enviarAlertaARabbit(message);
      }
    } catch (Exception e) {
      span.tag("error", e.getMessage());
    } finally {
      span.end();
    }
  }



  private double extraerTemperatura(String message) {
    return 3.0;
  }

}
