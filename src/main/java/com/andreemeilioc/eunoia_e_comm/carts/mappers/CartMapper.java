package com.andreemeilioc.eunoia_e_comm.carts.mappers;

import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.responses.CartItemBasicResponse;
import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.responses.CartWithItemsResponse;
import com.andreemeilioc.eunoia_e_comm.carts.models.entities.Cart;
import com.andreemeilioc.eunoia_e_comm.carts.models.entities.CartItem;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductWithDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface CartMapper {

    @Mappings({
            @Mapping(source = "cartItems", target = "items"),
            @Mapping(source = "account.accountProfile.email", target = "account.email")
    })
    CartWithItemsResponse cartEntityToWithItemsResponse(Cart cart);

    @Mappings({
            @Mapping(source = "unitPrice", target = "productUnitPriceBeforeDiscount"),
            @Mapping(source = "unitPrice", target = "productUnitPriceAfterDiscount")
    })
    ProductWithDiscountResponse productInCartItemToWithDiscountResponse(Product product);
}
