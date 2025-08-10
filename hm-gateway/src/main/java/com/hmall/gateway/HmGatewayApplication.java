package com.hmall.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@SpringBootApplication
public class HmGatewayApplication {
    public static void main(String[] args) {
        System.setProperty("spring.main.web-application-type", "reactive");
        SpringApplication.run(HmGatewayApplication.class, args);
    }
}
