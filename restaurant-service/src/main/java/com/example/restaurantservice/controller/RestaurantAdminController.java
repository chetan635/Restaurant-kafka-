package com.example.restaurantservice.controller;

import com.example.restaurantservice.entity.MenuItem;
import com.example.restaurantservice.entity.Restaurant;
import com.example.restaurantservice.entity.RestaurantOrder;
import com.example.restaurantservice.service.RestaurantOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/restaurants")
@RequiredArgsConstructor
public class RestaurantAdminController {

    private final RestaurantOrderService restaurantOrderService;

    @PostMapping
    public ResponseEntity<Restaurant> createRestaurant(@Valid @RequestBody Restaurant restaurant) {
        Restaurant created = restaurantOrderService.createRestaurant(restaurant);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Restaurant>> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantOrderService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }

    @PostMapping("/{id}/menu-items")
    public ResponseEntity<MenuItem> addMenuItem(@PathVariable Long id, @Valid @RequestBody MenuItem menuItem) {
        MenuItem createdItem = restaurantOrderService.addMenuItem(id, menuItem);
        return new ResponseEntity<>(createdItem, HttpStatus.CREATED);
    }

    @GetMapping("/{id}/orders")
    public ResponseEntity<List<RestaurantOrder>> getRestaurantOrders(@PathVariable Long id) {
        List<RestaurantOrder> orders = restaurantOrderService.getRestaurantOrders(id);
        return ResponseEntity.ok(orders);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Restaurant> updateRestaurantStatus(
            @PathVariable Long id,
            @RequestParam Boolean isOpen) {
        Restaurant updated = restaurantOrderService.updateRestaurantStatus(id, isOpen);
        return ResponseEntity.ok(updated);
    }
}
