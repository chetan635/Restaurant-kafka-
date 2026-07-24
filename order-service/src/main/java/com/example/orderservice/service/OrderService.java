package com.example.orderservice.service;

import com.example.orderservice.dto.OrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.entity.OrderStatus;
import com.example.orderservice.events.OrderCreatedEvent;
import com.example.orderservice.exception.InvalidOrderException;
import com.example.orderservice.exception.OrderNotFoundException;
import com.example.orderservice.kafka.OrderEventPublisher;
import com.example.orderservice.mapper.OrderMapper;
import com.example.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;
    private final OrderMapper orderMapper;

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Creating order for customer: {}, restaurant: {}", request.getCustomerId(), request.getRestaurantId());

        // Validate items and logic
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new InvalidOrderException("An order must contain at least one item");
        }

        // Calculate total amount
        BigDecimal totalAmount = request.getItems().stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Build Order
        Order order = Order.builder()
                .customerId(request.getCustomerId())
                .restaurantId(request.getRestaurantId())
                .status(OrderStatus.CREATED)
                .totalAmount(totalAmount)
                .build();

        // Map and add items
        for (var itemReq : request.getItems()) {
            if (itemReq.getQuantity() <= 0) {
                throw new InvalidOrderException("Item quantity must be greater than 0");
            }
            if (itemReq.getPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new InvalidOrderException("Item price must be greater than or equal to 0");
            }

            OrderItem orderItem = OrderItem.builder()
                    .foodItemId(itemReq.getFoodItemId())
                    .quantity(itemReq.getQuantity())
                    .price(itemReq.getPrice())
                    .build();
            order.addItem(orderItem);
        }

        // Persist order
        Order savedOrder = orderRepository.save(order);
        log.info("Order saved: {}", savedOrder.getId());

        // Publish event
        var eventItems = savedOrder.getItems().stream()
                .map(item -> com.example.orderservice.events.OrderItemEvent.builder()
                        .foodItemId(item.getFoodItemId())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .build())
                .collect(Collectors.toList());

        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("ORDER_CREATED")
                .orderId(savedOrder.getId())
                .customerId(savedOrder.getCustomerId())
                .restaurantId(savedOrder.getRestaurantId())
                .status(savedOrder.getStatus().name())
                .totalAmount(savedOrder.getTotalAmount())
                .createdAt(savedOrder.getCreatedAt() != null ? savedOrder.getCreatedAt() : java.time.Instant.now())
                .items(eventItems)
                .build();

        orderEventPublisher.publishOrderCreated(event);

        return orderMapper.toResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id " + id));
        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(orderMapper::toResponse)
                .collect(Collectors.toList());
    }
}
