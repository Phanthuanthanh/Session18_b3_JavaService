package com.example.b3.controller;

import com.example.b3.entity.Order;
import com.example.b3.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/auth/mock-login")
    public ResponseEntity<?> mockLogin(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        java.util.Date now = new java.util.Date();
        String token = io.jsonwebtoken.Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(new java.util.Date(now.getTime() + 3600000))
                .signWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                        "chuoi-bi-mat-sieu-cap-vip-pro-quan-tra-sua-b3-2026".getBytes(java.nio.charset.StandardCharsets.UTF_8)
                ))
                .compact();
        return ResponseEntity.ok(Map.of("accessToken", token));
    }

    @PostMapping("/orders")
    public ResponseEntity<Order> placeOrder(@AuthenticationPrincipal UserDetails userDetails,
                                            @RequestBody List<Map<String, Object>> items) {
        return ResponseEntity.ok(orderService.createOrder(userDetails.getUsername(), items));
    }

    @GetMapping("/orders/my")
    public ResponseEntity<List<Order>> getMyOrders(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(orderService.getMyOrderHistory(userDetails.getUsername()));
    }

    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<Order> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> statusRequest) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, statusRequest.get("status")));
    }
}