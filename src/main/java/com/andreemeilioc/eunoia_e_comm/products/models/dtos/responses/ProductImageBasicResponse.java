package com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses;

import jakarta.persistence.Id;
import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ProductImageBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String productImage;
}
