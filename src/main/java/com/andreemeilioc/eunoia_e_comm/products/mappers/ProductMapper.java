package com.andreemeilioc.eunoia_e_comm.products.mappers;

import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductImageBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductWithDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.ProductImage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    Product productWritingRequestToEntity(ProductWritingRequest request);
    ProductBasicResponse productEntityToBasicResponse(Product product);

    @Mappings({
            @Mapping(source = "unitPrice", target = "productUnitPriceBeforeDiscount"),
            @Mapping(source = "unitPrice", target = "productUnitPriceAfterDiscount")
    })
    ProductWithDiscountResponse productEntityToWithDiscountResponse(Product product);

    ProductImageBasicResponse productImageEntityToBasicResponse(ProductImage productImage);

    @Mappings({
            @Mapping(target = "unitPrice", ignore = true),
            @Mapping(target = "images", ignore = true)
    })
    ProductBasicResponse productEntityToBasicResponseIgnoreImages(Product product);
}
