package com.unfazeday.paymentgatewayaggregatorapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class PaymentGatewayAggregatorApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentGatewayAggregatorApiApplication.class, args);
    }

}
