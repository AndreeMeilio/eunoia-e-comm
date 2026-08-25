package com.andreemeilioc.eunoia_e_comm.payments.models.dtos.responses;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonPropertyOrder({
        "id",
        "paymentMethod",
        "paymentFee",
        "paymentFeeType"
})
public class PaymentBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String paymentMethod;
    private BigDecimal paymentFee;
    private String paymentFeeType;
}
