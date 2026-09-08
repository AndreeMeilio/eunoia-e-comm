package com.andreemeilioc.eunoia_e_comm.products.services.contract;


import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductStatusUpdateRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductCalculatedDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

public interface ProductServiceContract {
    Page<ProductBasicResponse> getAllProducts(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder,
            String categoryName,
            String sellerId,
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
    ProductBasicResponse createProduct(ProductWritingRequest request, List<MultipartFile> images);
    ProductBasicResponse updateProduct(ProductWritingRequest request, String productId);
    Boolean deleteProduct(String productId);

    ProductBasicResponse updateProductStatus(String productId, ProductStatusUpdateRequest request);

    ProductBasicResponse addProductImages(List<MultipartFile> images, String productId);
    Boolean deleteProductImage(String productImageId);
    Boolean clearProductImages(String productId);
    Resource viewProductImages(String fileName);
}
