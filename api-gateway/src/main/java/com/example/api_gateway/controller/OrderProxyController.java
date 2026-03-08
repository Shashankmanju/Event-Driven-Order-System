package com.example.api_gateway.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

/**
 * Order Proxy Controller - forwards requests to Order Service
 *
 * ENDPOINTS:
 * - POST /create - Create new order (AUTHENTICATED users only)
 *
 * This controller acts as a PROXY - it forwards requests to order-service:8081
 */
@RestController
@RequestMapping
public class OrderProxyController {

    @Value("${order.service.url}")
    private String orderServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * POST create order - forwards to order-service
     * AUTHENTICATED endpoint - any logged-in user can create order
     */
    @PostMapping("/create")
    public ResponseEntity<?> createOrder(@RequestBody String orderJson) {
        try {
            String url = orderServiceUrl + "/create";

            // Get authenticated username
            String username = SecurityContextHolder.getContext().getAuthentication().getName();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> request = new HttpEntity<>(orderJson, headers);

            return restTemplate.postForEntity(url, request, String.class);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Order service is unavailable: " + e.getMessage());
        }
    }
}

