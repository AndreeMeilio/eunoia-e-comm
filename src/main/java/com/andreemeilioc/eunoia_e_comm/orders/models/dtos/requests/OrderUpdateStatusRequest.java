package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.requests;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderUpdateStatusRequest {
    @NotEmpty
    private String orderId;
    @Pattern(regexp = "^(PENDING|CONFIRMED|PROCESSING|SHIPPED|DELIVERED|CANCELLED|COMPLETED)$", message = "the value of Order Status is either PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED, RETURNED or COMPLETED")
    private String newStatus;
    private String traceCode;
    private String notes;
}
