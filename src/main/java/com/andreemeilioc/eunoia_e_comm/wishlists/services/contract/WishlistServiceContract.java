package com.andreemeilioc.eunoia_e_comm.wishlists.services.contract;

import com.andreemeilioc.eunoia_e_comm.wishlists.models.dtos.requests.WishlistWritingRequest;
import com.andreemeilioc.eunoia_e_comm.wishlists.models.dtos.responses.WishlistBasicResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface WishlistServiceContract {
    Page<WishlistBasicResponse> getAllAccountWishlist(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    );

    WishlistBasicResponse addProductToWishlist(WishlistWritingRequest request);

    Boolean removeProductToWishlist(WishlistWritingRequest request);
}
