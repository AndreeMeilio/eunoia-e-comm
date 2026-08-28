package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderPaymentStatusEnum;
import com.andreemeilioc.eunoia_e_comm.payments.models.entities.PaymentFeeTypeEnum;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonPropertyOrder({
        "id",
        "attemptCounter",
        "paymentMethod",
        "paymentFee",
        "paymentFeeType",
        "paymentStatus",
        "paymentExpired",
        "paymentAmount"
})
public class OrderPaymentBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private Integer attemptCounter;
    private String paymentMethod;
    private BigDecimal paymentFee;
    private PaymentFeeTypeEnum paymentFeeType;
    private OrderPaymentStatusEnum paymentStatus;
    private LocalDateTime paymentExpired;
    private BigDecimal paymentAmount;
    private LocalDateTime paymentDate;
}
