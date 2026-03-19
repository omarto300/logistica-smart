package com.smart.processor.dataprocessor;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

  @Bean
  public DirectExchange alertsExchange() {
    return new DirectExchange("alerts-exchange");
  }

  @Bean
  public Queue alertsQueue() {
    return new Queue("alerts-queue", true);
  }

  @Bean
  public Binding binding(Queue alertsQueue, DirectExchange alertsExchange) {
    return BindingBuilder
        .bind(alertsQueue)
        .to(alertsExchange)
        .with("routing-key-alerts"); // 👈 debe coincidir exactamente
  }

  @Bean
  public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
    RabbitTemplate template = new RabbitTemplate(connectionFactory);
    template.setObservationEnabled(true); // ← igual que hiciste con Kafka ✅
    return template;
  }


}