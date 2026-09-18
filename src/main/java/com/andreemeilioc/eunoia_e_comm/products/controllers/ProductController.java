package com.andreemeilioc.eunoia_e_comm.products.controllers;

import com.andreemeilioc.eunoia_e_comm.core.requests.PageParam;
import com.andreemeilioc.eunoia_e_comm.core.requests.PageParamRequest;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductStatusUpdateRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.services.contract.ProductServiceContract;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductServiceContract productServiceContract;

    @GetMapping
    public ResponseEntity<GenericPageRestApiResponse<List<ProductBasicResponse>>> getAllProducts(
            @PageParam(defaultSortBy = "productName") PageParamRequest param,
            @RequestParam(name = "categoryName", required = false) String categoryName,
            @RequestParam(name = "sellerId", required = false) String sellerId
    ){
        System.out.println("Product Get All Controller");
        return ResponseUtils.pageResponse(
                productServiceContract.getAllProducts(
                        param.getPage(),
                        param.getSize(),
                        param.getSortBy(),
                        param.getSortOrder(),
                        categoryName,
                        sellerId,
                        param.getSearch()
                ),
                "The request for products has been successfully"
        );
    }

    @GetMapping("/account")
    public ResponseEntity<GenericPageRestApiResponse<List<ProductBasicResponse>>> getAllProductByAccount(
            @PageParam(defaultSortBy = "productName") PageParamRequest param,
            @RequestParam(name = "categoryName", required = false) String categoryName
    ){
        return ResponseUtils.pageResponse(
                productServiceContract.getAllProductBySeller(
                        param.getPage(),
                        param.getSize(),
                        param.getSortBy(),
                        param.getSortOrder(),
                        categoryName,
                        param.getSearch()
                ),
                "The request for products has been successfully"
        );
    }

    @GetMapping("/{productId}")
    public ResponseEntity<GenericRestApiResponse<ProductBasicResponse>> getDetailProduct(
            @PathVariable(name = "productId") String productId
    ){
        return ResponseUtils.okGenericResponse(
                productServiceContract.getDetailProduct(productId),
                "The product request has been successfully"
        );
    }

    @GetMapping("/image/view/{fileName}")
    public ResponseEntity<Resource> viewProductImage(@PathVariable(name = "fileName") String fileName){
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .body(productServiceContract.viewProductImages(fileName));
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<ProductBasicResponse>> createProduct(
            @Valid @RequestPart("product") ProductWritingRequest request,
            @RequestPart(name = "images", required = false) List<MultipartFile> images
    ){
        return ResponseUtils.createdGenericResponse(
                productServiceContract.createProduct(request, images),
                "The product creation has been successfully"
        );
    }

    @PostMapping("/{productId}/image/add")
    public ResponseEntity<GenericRestApiResponse<ProductBasicResponse>> addProductImage(
            @PathVariable(name = "productId") String productId,
            @RequestParam("images") List<MultipartFile> images
    ) {
        return ResponseUtils.createdGenericResponse(
                productServiceContract.addProductImages(images, productId),
                "The product images add has been successfully"
        );
    }

    @PutMapping("/{productId}")
    public ResponseEntity<GenericRestApiResponse<ProductBasicResponse>> updateProduct(
            @Valid @RequestBody ProductWritingRequest request,
            @PathVariable(name = "productId") String productId
    ){
        return ResponseUtils.okGenericResponse(
                productServiceContract.updateProduct(request, productId),
                "The product update has been successfully"
        );
    }

    @PutMapping("/{productId}/status/update")
    public ResponseEntity<GenericRestApiResponse<ProductBasicResponse>> updateStatusProduct(
            @PathVariable(name = "productId") String productId,
            @Valid @RequestBody ProductStatusUpdateRequest request
    ){
        return ResponseUtils.okGenericResponse(
                productServiceContract.updateProductStatus(productId, request),
                "The product status update has been successfully"
        );
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteProduct(
            @PathVariable(name = "productId") String productId
    ){
        return ResponseUtils.okGenericResponse(
                productServiceContract.deleteProduct(productId),
                "The product deletion has been successfully"
        );
    }

    @DeleteMapping("/image/{productImageId}")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteProductImage(
            @PathVariable(name = "productImageId") String productImageId
    ){
        return ResponseUtils.okGenericResponse(
                productServiceContract.deleteProductImage(productImageId),
                "The product image deletion has been successfully"
        );
    }

    @DeleteMapping("/{productId}/image/clear")
    public ResponseEntity<GenericRestApiResponse<Boolean>> clearProductImage(
            @PathVariable(name = "productId") String productId
    ){
        return ResponseUtils.okGenericResponse(
                productServiceContract.clearProductImages(productId),
                "The product image clearing has been successfully"
        );
    }
}
