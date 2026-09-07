package com.andreemeilioc.eunoia_e_comm.wishlists.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.RoleBasicResponse;
import com.andreemeilioc.eunoia_e_comm.core.requests.PageParam;
import com.andreemeilioc.eunoia_e_comm.core.requests.PageParamRequest;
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
            @PageParam(defaultSortBy = "accountId") PageParamRequest param
            ){
        return ResponseUtils.<WishlistBasicResponse>pageResponse(
                wishlistServiceContract.getAllAccountWishlist(param.getPage(), param.getSize(), param.getSortBy(), param.getSortOrder()),
                "The request for wishlists has been successfully"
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
