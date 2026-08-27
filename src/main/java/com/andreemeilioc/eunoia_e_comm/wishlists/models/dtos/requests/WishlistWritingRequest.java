package com.andreemeilioc.eunoia_e_comm.wishlists.models.dtos.requests;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class WishlistWritingRequest {
    @NotEmpty
    private String productId;
}
