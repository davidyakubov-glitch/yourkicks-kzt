package kz.yourkicks.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class OrderItemRequest {
    @NotNull
    private Long bootId;
    @Min(1)
    private Integer quantity = 1;

    public Long getBootId() {
        return bootId;
    }

    public void setBootId(Long bootId) {
        this.bootId = bootId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
