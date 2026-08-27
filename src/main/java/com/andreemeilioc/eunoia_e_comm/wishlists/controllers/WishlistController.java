package com.andreemeilioc.eunoia_e_comm.wishlists.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.RoleBasicResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import com.andreemeilioc.eunoia_e_comm.wishlists.models.dtos.requests.WishlistWritingRequest;
import com.andreemeilioc.eunoia_e_comm.wishlists.models.dtos.responses.WishlistBasicResponse;
import com.andreemeilioc.eunoia_e_comm.wishlists.services.contract.WishlistServiceContract;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlists")
public class WishlistController {

    @Autowired
    private WishlistServiceContract wishlistServiceContract;

    @GetMapping
    public ResponseEntity<GenericPageRestApiResponse<List<WishlistBasicResponse>>> getAllAccountWishlists(
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", required = false, defaultValue = "accountId") String sortBy,
            @RequestParam(name = "sortOrder", required = false, defaultValue = "asc") String sortOrder
    ){
        return ResponseUtils.<WishlistBasicResponse>pageResponse(
                wishlistServiceContract.getAllAccountWishlist(page, size, sortBy, sortOrder),
                "The request for wishlists has been successfully",
                page,
                size,
                sortBy,
                sortOrder
        );
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<WishlistBasicResponse>> addProductToWishlist(@Valid @RequestBody WishlistWritingRequest request){
        return ResponseUtils.createdGenericResponse(
                wishlistServiceContract.addProductToWishlist(request),
                "The product addition to wishlist has been successfully"
        );
    }

    @DeleteMapping
    public ResponseEntity<GenericRestApiResponse<Boolean>> removeProductToWishlist(@Valid @RequestBody WishlistWritingRequest request){
        return ResponseUtils.<Boolean>okGenericResponse(
                wishlistServiceContract.removeProductToWishlist(request),
                "The product deletion to wishlist has been successfully"
        );
    }

}
