package com.andreemeilioc.eunoia_e_comm.products.controllers;

import com.andreemeilioc.eunoia_e_comm.core.requests.PageParam;
import com.andreemeilioc.eunoia_e_comm.core.requests.PageParamRequest;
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
            @PageParam(defaultSortBy = "categoryName") PageParamRequest param
            ){
        return ResponseUtils.<CategoryBasicResponse>pageResponse(
                categoryServiceContract.getAllCategories(param.getPage(), param.getSize(), param.getSortBy(), param.getSortOrder(), param.getSearch()),
                "The request for categories has been successfully"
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
