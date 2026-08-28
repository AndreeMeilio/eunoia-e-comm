package com.andreemeilioc.eunoia_e_comm.products.mappers;

import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ReviewProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ReviewProductWithDocumentResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.ReviewProduct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface ReviewProductMapper {
    @Mappings({
            @Mapping(source = "reviewProductDocuments", target = "documents"),
            @Mapping(source = "account.accountProfile.email", target = "account.email")
    })
    ReviewProductWithDocumentResponse reviewProductEntityToWithDocumentResponse(ReviewProduct reviewProduct);
    ReviewProductBasicResponse reviewProductEntityToBasicResponse(ReviewProduct reviewProduct);
}
