package com.andreemeilioc.eunoia_e_comm.wishlists.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductEssentialResponse;
import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class WishlistBasicResponse {
    @EqualsAndHashCode.Include
    private String id;

//    private AccountBasicResponse account;
    private ProductBasicResponse product;
}
