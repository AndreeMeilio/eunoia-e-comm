package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.requests;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderCancelationRequest {
    @NotEmpty
    private String orderId;
    @NotEmpty
    private String reason;
}
