package com.andreemeilioc.eunoia_e_comm.products.services.contract;

import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.CategoryWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.CategoryBasicResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface CategoryServiceContract {
    Page<CategoryBasicResponse> getAllCategories(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder,
            String key
    );
    CategoryBasicResponse getDetailCategory(String categoryId);
    CategoryBasicResponse createCategory(CategoryWritingRequest request);
    CategoryBasicResponse updateCategory(CategoryWritingRequest request, String categoryId);
    Boolean deleteCategory(String categoryId);
    CategoryBasicResponse addProductToCategory(String categoryId, List<String> products);
    CategoryBasicResponse removeProductFromCategory(String categoryId, List<String> products);
}
