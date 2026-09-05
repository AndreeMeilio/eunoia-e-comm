package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonPropertyOrder({
        "id",
        "discountName",
        "discountValue",
        "discountValueType"
})
public class OrderDiscountBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String discountName;
    private String discountValue;
    private String discountValueType;
    private BigDecimal percentageDiscountMaxAmount;
}
