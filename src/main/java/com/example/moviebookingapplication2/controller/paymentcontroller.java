package com.example.moviebookingapplication2.controller;

import com.example.moviebookingapplication2.dto.paymentresponse;
import com.example.moviebookingapplication2.dto.verifypaymentdto;
import com.example.moviebookingapplication2.service.RazorpayClient;
import com.example.moviebookingapplication2.service.paymentservice;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class paymentcontroller {

    @Autowired private paymentservice service;
    @Autowired private RazorpayClient razorpay;
    @Autowired private JsonMapper jsonMapper;

    @PostMapping("/order/{bookingId}")
    public paymentresponse createOrder(@PathVariable("bookingId") Long bookingId,
                                       @RequestHeader("Idempotency-Key") String key,
                                       Authentication auth) {
        return paymentresponse.from(service.createOrder(bookingId, key, auth.getName()), razorpay.keyId());
    }

    @PostMapping("/verify")
    public paymentresponse verify(@Valid @RequestBody verifypaymentdto dto, Authentication auth) {
        return paymentresponse.from(service.verify(dto.razorpayOrderId(), dto.razorpayPaymentId(),
                dto.razorpaySignature(), auth.getName()), razorpay.keyId());
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> webhook(@RequestBody String body,
                                        @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature) {
        if (!razorpay.validWebhookSignature(body, signature)) {
            return ResponseEntity.badRequest().build();
        }
        Map<?, ?> event = jsonMapper.readValue(body, Map.class);
        if ("payment.captured".equals(event.get("event"))) {
            Map<?, ?> payload = (Map<?, ?>) event.get("payload");
            Map<?, ?> entity = (Map<?, ?>) ((Map<?, ?>) payload.get("payment")).get("entity");
            service.captured((String) entity.get("order_id"), (String) entity.get("id"),
                    ((Number) entity.get("amount")).longValue());
        }
        return ResponseEntity.ok().build();
    }
}
