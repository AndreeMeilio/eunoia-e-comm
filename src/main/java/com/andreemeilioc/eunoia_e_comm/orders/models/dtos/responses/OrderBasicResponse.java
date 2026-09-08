package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.orders.models.enums.OrderStatusEnum;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonPropertyOrder({
        "id",
        "orderTime",
        "totalPriceBeforeDiscount",
        "totalPriceAfterDiscount",
        "totalProducts",
        "orderStatus"
})
public class OrderBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private LocalDateTime orderTime;
    private BigDecimal totalPriceBeforeDiscount;
    private BigDecimal totalPriceAfterDiscount;
    private Integer totalProducts;
    private OrderStatusEnum orderStatus;
}
