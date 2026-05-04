package kz.yourkicks.dto;

import jakarta.validation.constraints.NotNull;
import kz.yourkicks.model.OrderStatus;

public class OrderStatusUpdateRequest {
    @NotNull
    private OrderStatus status;

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}
