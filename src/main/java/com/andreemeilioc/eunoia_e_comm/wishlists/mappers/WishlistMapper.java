package com.andreemeilioc.eunoia_e_comm.wishlists.mappers;

import com.andreemeilioc.eunoia_e_comm.wishlists.models.dtos.responses.WishlistBasicResponse;
import com.andreemeilioc.eunoia_e_comm.wishlists.models.entities.Wishlist;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface WishlistMapper {

    @Mappings({
            @Mapping(source = "account.accountProfile.email", target = "account.email")
    })
    WishlistBasicResponse wishlistEntityToBasicResponse(Wishlist wishlist);

}
