package com.andreemeilioc.eunoia_e_comm.carts.models.dtos.responses;

import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CartWithItemsResponse extends CartBasicResponse{
    Set<CartItemBasicResponse> items = new HashSet<>();
}
