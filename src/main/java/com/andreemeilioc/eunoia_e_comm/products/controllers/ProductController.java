package com.andreemeilioc.eunoia_e_comm.products.controllers;

import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductStatusUpdateRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.services.contract.ProductServiceContract;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductServiceContract productServiceContract;

    @GetMapping
    public ResponseEntity<GenericPageRestApiResponse<List<ProductBasicResponse>>> getAllProducts(
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", required = false, defaultValue = "productName") String sortBy,
            @RequestParam(name = "sortOrder", required = false, defaultValue = "asc") String sortOrder,
            @RequestParam(name = "categoryName", required = false) String categoryName,
            @RequestParam(name = "sellerId", required = false) String sellerId,
            @RequestParam(name = "s", required = false) String key
    ){
        return ResponseUtils.<ProductBasicResponse>pageResponse(
                productServiceContract.getAllProducts(page, size, sortBy, sortOrder, categoryName, sellerId, key),
                "The request for products has been successfully",
                page,
                size,
                sortBy,
                sortOrder
        );
    }

    @GetMapping("/account")
    public ResponseEntity<GenericPageRestApiResponse<List<ProductBasicResponse>>> getAllProductByAccount(
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", required = false, defaultValue = "productName") String sortBy,
            @RequestParam(name = "sortOrder", required = false, defaultValue = "asc") String sortOrder,
            @RequestParam(name = "categoryName", required = false) String categoryName,
            @RequestParam(name = "s", required = false) String key
    ){
        return ResponseUtils.<ProductBasicResponse>pageResponse(
                productServiceContract.getAllProductBySeller(page, size, sortBy, sortOrder, categoryName, key),
                "The request for products has been successfully",
                page,
                size,
                sortBy,
                sortOrder
        );
    }

    @GetMapping("/{productId}")
    public ResponseEntity<GenericRestApiResponse<ProductBasicResponse>> getDetailProduct(@PathVariable(name = "productId") String productId){
        return ResponseUtils.<ProductBasicResponse>okGenericResponse(
                productServiceContract.getDetailProduct(productId),
                "The product request has been successfully"
        );
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<ProductBasicResponse>> createProduct(
            @Valid @RequestPart("product") ProductWritingRequest request,
            @RequestPart(name = "images", required = false) List<MultipartFile> images
    ){
        return ResponseUtils.<ProductBasicResponse>createdGenericResponse(
                productServiceContract.createProduct(request, images),
                "The product creation has been successfully"
        );
    }

    @PutMapping("/{productId}")
    public ResponseEntity<GenericRestApiResponse<ProductBasicResponse>> updateProduct(@Valid @RequestBody ProductWritingRequest request, @PathVariable(name = "productId") String productId){
        return ResponseUtils.<ProductBasicResponse>okGenericResponse(
                productServiceContract.updateProduct(request, productId),
                "The product update has been successfully"
        );
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteProduct(@PathVariable(name = "productId") String productId){
        return ResponseUtils.<Boolean>okGenericResponse(
                productServiceContract.deleteProduct(productId),
                "The product deletion has been successfully"
        );
    }

    @PutMapping("/status/update")
    public ResponseEntity<GenericRestApiResponse<ProductBasicResponse>> updateStatusProduct(@Valid @RequestBody ProductStatusUpdateRequest request){
        return ResponseUtils.<ProductBasicResponse>okGenericResponse(
                productServiceContract.updateProductStatus(request),
                "The product status update has been successfully"
        );
    }

    @PostMapping("/{productId}/image/add")
    public ResponseEntity<GenericRestApiResponse<ProductBasicResponse>> addProductImage(
            @PathVariable(name = "productId") String productId,
            @RequestParam("images") List<MultipartFile> images
    ) {
        return ResponseUtils.<ProductBasicResponse>createdGenericResponse(
                productServiceContract.addProductImages(images, productId),
                "The product images add has been successfully"
        );
    };

    @DeleteMapping("/image/{productImageId}")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteProductImage(@PathVariable(name = "productImageId") String productImageId){
        return ResponseUtils.<Boolean>okGenericResponse(
                productServiceContract.deleteProductImage(productImageId),
                "The product image deletion has been successfully"
        );
    }

    @DeleteMapping("/{productId}/image/clear")
    public ResponseEntity<GenericRestApiResponse<Boolean>> clearProductImage(@PathVariable(name = "productId") String productId){
        return ResponseUtils.<Boolean>okGenericResponse(
                productServiceContract.clearProductImages(productId),
                "The product image clearing has been successfully"
        );
    }

    @GetMapping("/image/view/{fileName}")
    public ResponseEntity<Resource> viewProductImage(@PathVariable(name = "fileName") String fileName){
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .body(productServiceContract.viewProductImages(fileName));
    }
}
