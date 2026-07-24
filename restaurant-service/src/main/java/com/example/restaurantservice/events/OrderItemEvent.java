package com.example.restaurantservice.events;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemEvent {
    private Long foodItemId;
    private Integer quantity;
    private BigDecimal price;
}
