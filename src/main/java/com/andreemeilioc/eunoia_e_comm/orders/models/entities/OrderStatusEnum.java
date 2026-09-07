package com.andreemeilioc.eunoia_e_comm.orders.models.entities;

import java.util.ArrayList;
import java.util.List;

public enum OrderStatusEnum {
    PENDING,
    CONFIRMED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    COMPLETED;

    public static List<OrderStatusEnum> getStateStatus(OrderStatusEnum orderStatusEnum){
        return switch (orderStatusEnum){
            case PENDING -> List.of(CONFIRMED, CANCELLED);
            case CONFIRMED -> List.of(PROCESSING, CANCELLED);
            case PROCESSING -> List.of(SHIPPED, CANCELLED);
            case SHIPPED -> List.of(DELIVERED);
            case DELIVERED -> List.of(COMPLETED);
            default -> List.of();
        };
    }
}
