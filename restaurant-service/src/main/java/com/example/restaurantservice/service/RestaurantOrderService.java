package com.example.restaurantservice.service;

import com.example.restaurantservice.entity.MenuItem;
import com.example.restaurantservice.entity.Restaurant;
import com.example.restaurantservice.entity.RestaurantOrder;
import com.example.restaurantservice.entity.RestaurantOrderStatus;
import com.example.restaurantservice.events.OrderAcceptedEvent;
import com.example.restaurantservice.events.OrderCreatedEvent;
import com.example.restaurantservice.events.OrderRejectedEvent;
import com.example.restaurantservice.exception.*;
import com.example.restaurantservice.kafka.RestaurantEventProducer;
import com.example.restaurantservice.repository.MenuItemRepository;
import com.example.restaurantservice.repository.RestaurantOrderRepository;
import com.example.restaurantservice.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RestaurantOrderService {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;
    private final RestaurantOrderRepository restaurantOrderRepository;
    private final RestaurantEventProducer eventProducer;

    @Transactional
    public void processOrder(OrderCreatedEvent event) {
        log.info("Event received: Processing order {} for restaurant {}", event.getOrderId(), event.getRestaurantId());

        // 1. Idempotency Check
        if (restaurantOrderRepository.existsById(event.getOrderId())) {
            log.warn("Duplicate event: Order {} has already been processed. Skipping.", event.getOrderId());
            return;
        }

        log.info("Validation started for order {}", event.getOrderId());
        RestaurantOrder decision;

        try {
            // 2. Load and validate restaurant
            Restaurant restaurant = restaurantRepository.findById(event.getRestaurantId())
                    .orElseThrow(() -> new RestaurantNotFoundException("Restaurant not found"));
            log.info("Restaurant found: {}", restaurant.getName());

            if (!restaurant.getIsOpen()) {
                throw new RestaurantClosedException("Restaurant is closed");
            }

            log.info("event", event);

            // 3. Verify menu items
            if (event.getItems() == null || event.getItems().isEmpty()) {
                throw new MenuItemNotFoundException("No items provided in the order");
            }

            for (var item : event.getItems()) {
                MenuItem menuItem = menuItemRepository.findByIdAndRestaurantId(item.getFoodItemId(), restaurant.getId())
                        .orElseThrow(() -> new MenuItemNotFoundException("Menu item with id " + item.getFoodItemId() + " not found"));
                
                if (!menuItem.getAvailable()) {
                    throw new MenuItemUnavailableException("Menu item " + menuItem.getName() + " is unavailable");
                }
            }

            log.info("Menu validation complete for order {}", event.getOrderId());

            // 4. Accept Order
            decision = RestaurantOrder.builder()
                    .orderId(event.getOrderId())
                    .restaurantId(event.getRestaurantId())
                    .status(RestaurantOrderStatus.ACCEPTED)
                    .processedAt(Instant.now())
                    .build();

            restaurantOrderRepository.save(decision);
            log.info("Order accepted: {}", event.getOrderId());

            // Publish accepted event
            OrderAcceptedEvent acceptedEvent = OrderAcceptedEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .orderId(event.getOrderId())
                    .restaurantId(event.getRestaurantId())
                    .customerId(event.getCustomerId())
                    .totalAmount(event.getTotalAmount())
                    .estimatedPreparationTime(30) // Default prep time in minutes
                    .acceptedAt(decision.getProcessedAt())
                    .build();
            
            eventProducer.publishOrderAccepted(acceptedEvent);

        } catch (RestaurantNotFoundException | RestaurantClosedException | MenuItemNotFoundException | MenuItemUnavailableException e) {
            log.warn("Order rejected due to validation failure: {}. Reason: {}", event.getOrderId(), e.getMessage());

            // 5. Reject Order
            decision = RestaurantOrder.builder()
                    .orderId(event.getOrderId())
                    .restaurantId(event.getRestaurantId())
                    .status(RestaurantOrderStatus.REJECTED)
                    .rejectionReason(e.getMessage())
                    .processedAt(Instant.now())
                    .build();

            restaurantOrderRepository.save(decision);

            // Publish rejected event
            OrderRejectedEvent rejectedEvent = OrderRejectedEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .orderId(event.getOrderId())
                    .restaurantId(event.getRestaurantId())
                    .rejectionReason(decision.getRejectionReason())
                    .rejectedAt(decision.getProcessedAt())
                    .build();

            eventProducer.publishOrderRejected(rejectedEvent);
        }
    }

    // Admin APIs Support
    @Transactional
    public Restaurant createRestaurant(Restaurant restaurant) {
        return restaurantRepository.save(restaurant);
    }

    @Transactional(readOnly = true)
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurant not found with id: " + id));
    }

    @Transactional
    public MenuItem addMenuItem(Long restaurantId, MenuItem item) {
        Restaurant restaurant = getRestaurantById(restaurantId);
        item.setRestaurant(restaurant);
        return menuItemRepository.save(item);
    }

    @Transactional(readOnly = true)
    public List<RestaurantOrder> getRestaurantOrders(Long restaurantId) {
        // Verify restaurant exists first
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new RestaurantNotFoundException("Restaurant not found with id: " + restaurantId);
        }
        return restaurantOrderRepository.findByRestaurantId(restaurantId);
    }

    @Transactional
    public Restaurant updateRestaurantStatus(Long restaurantId, Boolean isOpen) {
        Restaurant restaurant = getRestaurantById(restaurantId);
        restaurant.setIsOpen(isOpen);
        return restaurantRepository.save(restaurant);
    }
}
