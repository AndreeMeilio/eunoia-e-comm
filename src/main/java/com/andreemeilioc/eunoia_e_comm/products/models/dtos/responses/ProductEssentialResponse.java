package com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.products.models.entities.ProductStatusEnum;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ProductEssentialResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String productName;
    private String description;
    private BigDecimal stock;
    private ProductStatusEnum status;
    private String image;
    private CategoryBasicResponse category;
}
