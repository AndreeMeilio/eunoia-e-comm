package com.andreemeilioc.eunoia_e_comm.carts.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductBasicResponse;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonPropertyOrder({
        "id",
        "quantity",
        "totalPrice",
        "product",
})
public class CartItemBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private BigDecimal quantity;
    private BigDecimal totalPrice;
    private ProductBasicResponse product;
}
