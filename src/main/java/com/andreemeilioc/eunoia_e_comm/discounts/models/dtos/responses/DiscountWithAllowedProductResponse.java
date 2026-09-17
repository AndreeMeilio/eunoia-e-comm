package com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductEssentialResponse;
import lombok.*;

import java.util.Set;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DiscountWithAllowedProductResponse extends DiscountBasicResponse{
    private Set<ProductEssentialResponse> allowedProducts;
}
