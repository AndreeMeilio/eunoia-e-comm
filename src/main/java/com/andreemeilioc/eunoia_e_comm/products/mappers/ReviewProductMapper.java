package com.andreemeilioc.eunoia_e_comm.products.mappers;

import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ReviewProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.ReviewProduct;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ReviewProductMapper {
    ReviewProductBasicResponse reviewProductEntityToBasicResponse(ReviewProduct reviewProduct);
}
