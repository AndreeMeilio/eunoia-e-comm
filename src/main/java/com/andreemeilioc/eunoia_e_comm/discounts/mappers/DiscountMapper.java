package com.andreemeilioc.eunoia_e_comm.discounts.mappers;

import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.requests.DiscountWritingRequest;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses.DiscountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses.DiscountWithAllowedProductResponse;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DiscountMapper {

    Discount discountWritingRequestToEntity(DiscountWritingRequest request);
    DiscountBasicResponse discountEntityToBasicResponse(Discount discount);
    DiscountWithAllowedProductResponse discountEntityToWithAllowedProductResponse(Discount discount);
}
