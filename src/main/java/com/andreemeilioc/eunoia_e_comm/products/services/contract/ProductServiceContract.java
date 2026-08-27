package com.andreemeilioc.eunoia_e_comm.products.services.contract;


import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductStatusUpdateRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductCalculatedDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import org.springframework.data.domain.Page;

public interface ProductServiceContract {
    Page<ProductBasicResponse> getAllProducts(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder,
            String categoryName,
            String key
    );
    Page<ProductBasicResponse> getAllProductBySeller(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder,
            String categoryName,
            String key
    );
    ProductBasicResponse getDetailProduct(String productId);
    ProductBasicResponse createProduct(ProductWritingRequest request);
    ProductBasicResponse updateProduct(ProductWritingRequest request, String productId);
    Boolean deleteProduct(String productId);

    ProductBasicResponse updateProductStatus(ProductStatusUpdateRequest request);
}
