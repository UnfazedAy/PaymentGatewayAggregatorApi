package com.unfazeday.paymentgatewayaggregatorapi.client.paystack;

import com.unfazeday.paymentgatewayaggregatorapi.client.paystack.dto.PaystackInitRequest;
import com.unfazeday.paymentgatewayaggregatorapi.client.paystack.dto.PaystackInitResponse;
import com.unfazeday.paymentgatewayaggregatorapi.client.paystack.dto.PaystackVerifyResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@FeignClient(
        name = "paystack-client",
        url = "${paystack.base-url}",
        configuration = PaystackConfig.class
)
public interface PaystackClient {

    @PostMapping(path = "/transaction/initialize")
    PaystackInitResponse initializeTransaction(@RequestBody PaystackInitRequest request);

    @GetMapping(path = "/transaction/verify/{reference}")
    PaystackVerifyResponse verifyTransaction(@PathVariable String reference);

}
