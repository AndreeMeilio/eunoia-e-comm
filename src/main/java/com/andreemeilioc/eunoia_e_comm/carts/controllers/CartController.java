package com.andreemeilioc.eunoia_e_comm.carts.controllers;

import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.requests.CartItemQuantityWritingRequest;
import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.responses.CartWithItemsResponse;
import com.andreemeilioc.eunoia_e_comm.carts.services.contract.CartServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductQuantityWritingRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
public class CartController {

    @Autowired
    private CartServiceContract cartServiceContract;

    @GetMapping("/account")
    public ResponseEntity<GenericRestApiResponse<CartWithItemsResponse>> getCartAccount(){
        return ResponseUtils.okGenericResponse(
                cartServiceContract.getCartAccount(),
                "The Cart account request has been successfully"
        );
    }

    @PostMapping("/product/add")
    public ResponseEntity<GenericRestApiResponse<CartWithItemsResponse>> addProductToCart(
            @Valid @RequestBody ProductQuantityWritingRequest request
    ){
        return ResponseUtils.createdGenericResponse(
                cartServiceContract.addItemToCart(request),
                "The Cart product adding has been successfully"
        );
    }

    @PutMapping("/item/{cartItemId}/quantity")
    public ResponseEntity<GenericRestApiResponse<CartWithItemsResponse>> updateCartItemQuantity(
            @PathVariable(name = "cartItemId") String cartItemId,
            @Valid @RequestBody CartItemQuantityWritingRequest request
    ){
        return ResponseUtils.createdGenericResponse(
                cartServiceContract.updateQuantityCartItem(cartItemId, request),
                "The Cart quantity update has been successfully"
        );
    }

    @DeleteMapping("/account")
    public ResponseEntity<GenericRestApiResponse<CartWithItemsResponse>> clearCartAccount(){
        return ResponseUtils.okGenericResponse(
                cartServiceContract.clearCartAccount(),
                "The Cart account clearing has been successfully"
        );
    }

    @DeleteMapping("/product/remove/{productId}")
    public ResponseEntity<GenericRestApiResponse<CartWithItemsResponse>> removeProductFromCart(
            @PathVariable(name = "productId") String productId
    ){
        return ResponseUtils.okGenericResponse(
                cartServiceContract.removeItemToCart(productId),
                "The Product removing from cart has been successfully"
        );
    }
}
