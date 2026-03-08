package com.example.api_gateway.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

/**
 * Product Proxy Controller - forwards requests to Product Service
 *
 * ENDPOINTS:
 * - GET /api/products - View all products (PUBLIC)
 * - POST /api/products - Add product (ADMIN ONLY)
 *
 * This controller acts as a PROXY - it forwards requests to product-service:8082
 */
@RestController
@RequestMapping("/api/products")
public class ProductProxyController {

    @Value("${product.service.url}")
    private String productServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * GET all products - forwards to product-service
     * PUBLIC endpoint - no authentication needed
     */
    @GetMapping
    public ResponseEntity<?> getAllProducts() {
        try {
            String url = productServiceUrl + "/api/products";
            return restTemplate.getForEntity(url, String.class);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Product service is unavailable: " + e.getMessage());
        }
    }

    /**
     * POST new product - forwards to product-service
     * ADMIN ONLY - checked by SecurityConfig
     */
    @PostMapping
    public ResponseEntity<?> addProduct(@RequestBody String productJson) {
        try {
            String url = productServiceUrl + "/api/products";

            // Get authenticated username
            String username = SecurityContextHolder.getContext().getAuthentication().getName();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> request = new HttpEntity<>(productJson, headers);

            return restTemplate.postForEntity(url, request, String.class);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Product service is unavailable: " + e.getMessage());
        }
    }
}

