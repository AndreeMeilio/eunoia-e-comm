package com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses.DiscountBasicResponse;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@JsonPropertyOrder({
        "id",
        "productName",
        "description",
        "productUnitPriceBeforeDiscount",
        "productUnitPriceAfterDiscount",
        "stock",
        "status",
        "image"
})
public class ProductWithDiscountResponse extends ProductEssentialResponse{
    private BigDecimal productUnitPriceBeforeDiscount;
    private BigDecimal productUnitPriceAfterDiscount;
}
