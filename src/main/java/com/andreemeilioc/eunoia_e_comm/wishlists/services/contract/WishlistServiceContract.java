package com.andreemeilioc.eunoia_e_comm.wishlists.services.contract;

import com.andreemeilioc.eunoia_e_comm.wishlists.models.dtos.requests.WishlistWritingRequest;
import com.andreemeilioc.eunoia_e_comm.wishlists.models.dtos.responses.WishlistBasicResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface WishlistServiceContract {
    List<WishlistBasicResponse> getAllAccountWishlist();
    WishlistBasicResponse addProductToWishlist(WishlistWritingRequest request);
    Boolean removeProductToWishlist(WishlistWritingRequest request);
}
