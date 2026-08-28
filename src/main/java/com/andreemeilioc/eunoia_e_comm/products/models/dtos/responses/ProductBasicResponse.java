package com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.products.models.entities.ProductImage;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.ProductStatusEnum;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.math.BigDecimal;
import java.util.Set;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@JsonPropertyOrder({
        "id",
        "productName",
        "description",
        "unitPrice",
        "stock",
        "status",
        "images"
})
public class ProductBasicResponse extends ProductEssentialResponse{
    private BigDecimal unitPrice;
    private Set<ProductImageBasicResponse> images;
}
