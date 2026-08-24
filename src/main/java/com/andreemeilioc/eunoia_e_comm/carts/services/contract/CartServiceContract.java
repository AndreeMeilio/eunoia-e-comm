package com.andreemeilioc.eunoia_e_comm.carts.services.contract;

import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.requests.CartItemQuantityWritingRequest;
import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.requests.CartWritingRequest;
import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.responses.CartBasicResponse;
import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.responses.CartWithItemsResponse;

public interface CartServiceContract {
    CartWithItemsResponse addItemToCart(CartWritingRequest request);
    CartWithItemsResponse removeItemToCart(String productId);
    CartWithItemsResponse getCartAccount();
    CartWithItemsResponse clearCartAccount();
    CartWithItemsResponse updateQuantityCartItem(CartItemQuantityWritingRequest request);
}
