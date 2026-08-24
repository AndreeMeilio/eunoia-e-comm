package com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.products.models.entities.ProductStatusEnum;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonPropertyOrder({
        "id",
        "productName",
        "description",
        "unitPrice",
        "stock",
        "status",
        "image"
})
public class ProductBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String productName;
    private String description;
    private BigDecimal unitPrice;
    private BigDecimal stock;
    private ProductStatusEnum status;
    private String image;
    private CategoryBasicResponse category;
}
