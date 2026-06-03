package com.example.b3.service;

import com.example.b3.entity.*;
import com.example.b3.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @Transactional
    public Order createOrder(String email, List<Map<String, Object>> itemsRequest) {
        User user = userRepository.findByEmail(email).orElseGet(() ->
                userRepository.save(User.builder().email(email).role("ROLE_CUSTOMER").build())
        );

        Order order = Order.builder()
                .user(user)
                .createdDate(LocalDateTime.now())
                .status("PENDING")
                .totalMoney(BigDecimal.ZERO)
                .build();

        Order savedOrder = orderRepository.save(order);
        BigDecimal total = BigDecimal.ZERO;

        for (Map<String, Object> item : itemsRequest) {
            Long productId = Long.valueOf(item.get("productId").toString());
            Integer quantity = Integer.valueOf(item.get("quantity").toString());

            Product product = productRepository.findById(productId)
                    .orElseGet(() -> productRepository.save(Product.builder().name("Trà sữa mẫu").price(new BigDecimal("40000")).build()));

            BigDecimal itemTotal = product.getPrice().multiply(new BigDecimal(quantity));
            total = total.add(itemTotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(savedOrder)
                    .product(product)
                    .quantity(quantity)
                    .priceBuy(product.getPrice())
                    .build();
            orderItemRepository.save(orderItem);
        }

        savedOrder.setTotalMoney(total);
        return orderRepository.save(savedOrder);
    }

    public List<Order> getMyOrderHistory(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Người dùng chưa tồn tại đơn hàng!"));
        return orderRepository.findByUser(user);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng ID: " + orderId));
        order.setStatus(status);
        return orderRepository.save(order);
    }
}