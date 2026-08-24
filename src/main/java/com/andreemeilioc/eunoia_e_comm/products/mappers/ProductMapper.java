package com.andreemeilioc.eunoia_e_comm.products.mappers;

import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    Product productWritingRequestToEntity(ProductWritingRequest request);
    ProductBasicResponse productEntityToBasicResponse(Product product);
}
