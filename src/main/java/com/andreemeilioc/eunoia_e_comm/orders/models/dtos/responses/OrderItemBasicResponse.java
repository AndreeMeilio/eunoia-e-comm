package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonPropertyOrder({
        "id",
        "productId",
        "productName",
        "productUnitPriceBeforeDiscount",
        "productUnitPriceAfterDiscount",
        "discountName",
        "discountValue",
        "quantity",
        "totalPrice"
})
public class OrderItemBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String productId;
    private String productName;
    private BigDecimal productUnitPriceBeforeDiscount;
    private BigDecimal productUnitPriceAfterDiscount;
    private String discountName;
    private Integer discountValue;
    private BigDecimal quantity;
    private BigDecimal totalPrice;
}
