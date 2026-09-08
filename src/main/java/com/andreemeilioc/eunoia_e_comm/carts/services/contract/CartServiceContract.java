package com.andreemeilioc.eunoia_e_comm.carts.services.contract;

import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.requests.CartItemQuantityWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductQuantityWritingRequest;
import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.responses.CartWithItemsResponse;

public interface CartServiceContract {
    CartWithItemsResponse addItemToCart(ProductQuantityWritingRequest request);
    CartWithItemsResponse removeItemToCart(String productId);
    CartWithItemsResponse getCartAccount();
    CartWithItemsResponse clearCartAccount();
    CartWithItemsResponse updateQuantityCartItem(String cartItemId, CartItemQuantityWritingRequest request);
}
