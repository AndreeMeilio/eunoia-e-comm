package com.andreemeilioc.eunoia_e_comm.products.controllers;

import com.andreemeilioc.eunoia_e_comm.core.requests.PageParam;
import com.andreemeilioc.eunoia_e_comm.core.requests.PageParamRequest;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ReviewProductWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ReviewProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ReviewProductWithDocumentResponse;
import com.andreemeilioc.eunoia_e_comm.products.services.contract.ReviewProductServiceContract;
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
@RequestMapping("/api/review-products")
public class ReviewProductController {

    @Autowired
    private ReviewProductServiceContract reviewProductServiceContract;

    @GetMapping("/product/{productId}")
    public ResponseEntity<GenericPageRestApiResponse<List<ReviewProductWithDocumentResponse>>> getAllReviewProducts(
            @PathVariable(name = "productId") String productId,
            @PageParam(defaultSortBy = "rating", defaultSortOrder = "desc") PageParamRequest param
    ){
        return ResponseUtils.pageResponse(
                reviewProductServiceContract.getAllReviewProduct(
                        productId,
                        param.getPage(),
                        param.getSize(),
                        param.getSortBy(),
                        param.getSortOrder()
                ),
                "The review product request has been successfully"
        );
    }

    @GetMapping("/{reviewProductId}")
    public ResponseEntity<GenericRestApiResponse<ReviewProductBasicResponse>> getDetailReviewProduct(
            @PathVariable(name = "reviewProductId") String reviewProductId
    ){
        return ResponseUtils.okGenericResponse(
                reviewProductServiceContract.getDetailReviewProduct(reviewProductId),
                "The Review Product Detail request has been successfully"
        );
    }

    @GetMapping("/document/view/{fileName}")
    public ResponseEntity<Resource> viewReviewProductDocumentView(@PathVariable(name = "fileName") String fileName){
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .body(reviewProductServiceContract.viewReviewProductDocument(fileName));
    }

    @PostMapping("/product/{productId}")
    public ResponseEntity<GenericRestApiResponse<ReviewProductBasicResponse>> createReviewProduct(
            @PathVariable(name = "productId") String productId,
            @Valid @RequestPart("reviewProduct") ReviewProductWritingRequest request,
            @RequestPart(value = "documents", required = false) List<MultipartFile> documents
    ){
        return ResponseUtils.createdGenericResponse(
                reviewProductServiceContract.createReviewProduct(productId, request, documents),
                "The Review Product creation has been successfully"
        );
    }

    @PostMapping("/{reviewProductId}/document/add")
    public ResponseEntity<GenericRestApiResponse<ReviewProductBasicResponse>> addReviewProductDocument(
            @RequestPart("documents") List<MultipartFile> documents,
            @PathVariable (name = "reviewProductId") String reviewProductId
    ){
        return ResponseUtils.createdGenericResponse(
                reviewProductServiceContract.addReviewProductDocument(documents, reviewProductId),
                "The Review Product Document add has been successfully"
        );
    }

    @PutMapping("/{reviewProductId}")
    public ResponseEntity<GenericRestApiResponse<ReviewProductBasicResponse>> updateReviewProduct(
            @Valid @RequestBody ReviewProductWritingRequest request,
            @PathVariable(name = "reviewProductId") String reviewProductId
    ){
        return ResponseUtils.createdGenericResponse(
                reviewProductServiceContract.updateReviewProduct(request, reviewProductId),
                "The Review Product update has been successfully"
        );
    }

    @DeleteMapping("/{reviewProductId}")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteReviewProduct(
            @PathVariable(name = "reviewProductId") String reviewProductId
    ){
        return ResponseUtils.okGenericResponse(
                reviewProductServiceContract.deleteReviewProduct(reviewProductId),
                "The Review Product deletion has been successfully"
        );
    }

    @DeleteMapping("/document/{reviewProductDocumentId}")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteReviewProductDocument(
            @PathVariable(name = "reviewProductDocumentId") String reviewProductDocumentId
    ){
        return ResponseUtils.okGenericResponse(
                reviewProductServiceContract.deleteReviewProductDocument(reviewProductDocumentId),
                "The Review Product Document deletion has been successfully"
        );
    }

    @DeleteMapping("/{reviewProductId}/document/clear")
    public ResponseEntity<GenericRestApiResponse<Boolean>> clearReviewProductDocument(
            @PathVariable(name = "reviewProductId") String reviewProductId
    ){
        return ResponseUtils.okGenericResponse(
                reviewProductServiceContract.clearReviewProductDocuments( reviewProductId),
                "The Review Product Document clearing has been successfully"
        );
    }
}
