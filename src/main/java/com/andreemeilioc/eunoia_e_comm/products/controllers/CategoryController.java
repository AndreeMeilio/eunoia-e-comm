package com.andreemeilioc.eunoia_e_comm.products.controllers;

import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.CategoryWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.CategoryBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.services.contract.CategoryServiceContract;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.apache.catalina.connector.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryServiceContract categoryServiceContract;

    @GetMapping
    public ResponseEntity<GenericPageRestApiResponse<List<CategoryBasicResponse>>> getAllCategories(
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", required = false, defaultValue = "categoryName") String sortBy,
            @RequestParam(name = "sortOrder", required = false, defaultValue = "asc") String sortOrder,
            @RequestParam(name = "s", required = false) String key
    ){
        return ResponseUtils.<CategoryBasicResponse>pageResponse(
                categoryServiceContract.getAllCategories(page, size, sortBy, sortOrder, key),
                "The request for categories has been successfully",
                page,
                size,
                sortBy,
                sortOrder
        );
    }

    @GetMapping("/{categoryId}")
    public ResponseEntity<GenericRestApiResponse<CategoryBasicResponse>> getDetailCategory(@PathVariable(name = "categoryId") String categoryId){
        return ResponseUtils.<CategoryBasicResponse>okGenericResponse(
                categoryServiceContract.getDetailCategory(categoryId),
                "The category request has been successfully"
        );
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<CategoryBasicResponse>> createCategory(@Valid @RequestBody CategoryWritingRequest request){
        return ResponseUtils.<CategoryBasicResponse>createdGenericResponse(
                categoryServiceContract.createCategory(request),
                "The category creation has been successfully"
        );
    }

    @PutMapping("/{categoryId}")
    public ResponseEntity<GenericRestApiResponse<CategoryBasicResponse>> updateCategory(@Valid @RequestBody CategoryWritingRequest request, @PathVariable(name = "categoryId") String categoryId){
        return ResponseUtils.<CategoryBasicResponse>okGenericResponse(
                categoryServiceContract.updateCategory(request,categoryId),
                "The category update has been successfully"
        );
    }

    @DeleteMapping("/{categoryId}")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteCategory(@PathVariable(name = "categoryId") String categoryId){
        return ResponseUtils.<Boolean>okGenericResponse(
                categoryServiceContract.deleteCategory(categoryId),
                "The category deletion has been successfully"
        );
    }

    @Transactional
    @PutMapping("/{categoryId}/products/add")
    public ResponseEntity<GenericRestApiResponse<CategoryBasicResponse>> addProductsToCategory(
            @PathVariable(name = "categoryId") String categoryId,
            @RequestBody List<String> products
    ) {
        return ResponseUtils.<CategoryBasicResponse>okGenericResponse(
                categoryServiceContract.addProductToCategory(categoryId, products),
                "The category product adding has been successfully"
        );
    }

    @Transactional
    @PutMapping("/{categoryId}/products/remove")
    public ResponseEntity<GenericRestApiResponse<CategoryBasicResponse>> removeProductsToCategory(
            @PathVariable(name = "categoryId") String categoryId,
            @RequestBody List<String> products
    ) {
        return ResponseUtils.<CategoryBasicResponse>okGenericResponse(
                categoryServiceContract.removeProductFromCategory(categoryId, products),
                "The category product removing has been successfully"
        );
    }
}
