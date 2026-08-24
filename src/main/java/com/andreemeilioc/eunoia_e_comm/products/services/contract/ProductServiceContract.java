package com.andreemeilioc.eunoia_e_comm.products.services.contract;


import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductBasicResponse;
import org.springframework.data.domain.Page;

public interface ProductServiceContract {
    Page<ProductBasicResponse> getAllProducts(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    );
    Page<ProductBasicResponse> getAllProductBySeller(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    );
    ProductBasicResponse getDetailProduct(String productId);
    ProductBasicResponse createProduct(ProductWritingRequest request);
    ProductBasicResponse updateProduct(ProductWritingRequest request, String productId);
    Boolean deleteProduct(String productId);
}
