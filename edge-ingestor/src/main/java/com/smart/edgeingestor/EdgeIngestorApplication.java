package com.smart.edgeingestor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
@EnableConfigurationProperties({MqttProperties.class})
public class EdgeIngestorApplication {

  public static void main(String[] args) {
    SpringApplication.run(EdgeIngestorApplication.class, args);
  }

}
