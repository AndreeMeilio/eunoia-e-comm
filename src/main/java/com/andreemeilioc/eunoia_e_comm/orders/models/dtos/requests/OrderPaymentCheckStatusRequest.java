package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.requests;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

// FOR NOW I AM USING THIS BEFORE CONNECTING TO PAYMENT GATEWAY

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderPaymentCheckStatusRequest {
    @NotEmpty
    private String orderPaymentId;
    @NotEmpty
    @Pattern(regexp = "^(PAID|FAILED|EXPIRED)$", message = "the value of payment status is either PAID, FAILED or EXPIRED")
    private String orderPaymentStatus;
    @NotNull
    private BigDecimal orderPaymentAmount;
}
