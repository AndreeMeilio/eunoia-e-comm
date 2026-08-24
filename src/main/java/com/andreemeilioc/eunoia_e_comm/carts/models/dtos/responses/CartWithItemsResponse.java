package com.andreemeilioc.eunoia_e_comm.carts.models.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartWithItemsResponse extends CartBasicResponse{
    Set<CartItemBasicResponse> items;
}
