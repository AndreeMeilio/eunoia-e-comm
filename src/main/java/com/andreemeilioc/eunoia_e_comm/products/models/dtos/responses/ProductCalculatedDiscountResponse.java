package com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses.DiscountBasicResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductCalculatedDiscountResponse {
    private ProductWithDiscountResponse productWithDiscount;
    private DiscountBasicResponse discount;
}
