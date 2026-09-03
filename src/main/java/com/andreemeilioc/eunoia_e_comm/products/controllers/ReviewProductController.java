package com.andreemeilioc.eunoia_e_comm.products.controllers;

import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ReviewProductWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ReviewProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ReviewProductWithDocumentResponse;
import com.andreemeilioc.eunoia_e_comm.products.services.contract.ReviewProductServiceContract;
import jakarta.validation.Valid;
import org.apache.tomcat.util.http.ResponseUtil;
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
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", required = false, defaultValue = "rating") String sortBy,
            @RequestParam(name = "sortOrder", required = false, defaultValue = "desc") String sortOrder
    ){
        return ResponseUtils.<ReviewProductWithDocumentResponse>pageResponse(
                reviewProductServiceContract.getAllReviewProduct(productId, page, size, sortBy, sortOrder),
                "The review product request has been successfully",
                page,
                size,
                sortBy,
                sortOrder
        );
    }

    @GetMapping("/{reviewProductId}")
    public ResponseEntity<GenericRestApiResponse<ReviewProductBasicResponse>> getDetailReviewProduct(@PathVariable(name = "reviewProductId") String reviewProductId){
        return ResponseUtils.okGenericResponse(
                reviewProductServiceContract.getDetailReviewProduct(reviewProductId),
                "The Review Product Detail request has been successfully"
        );
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<ReviewProductBasicResponse>> createReviewProduct(
            @Valid @RequestPart("reviewProduct") ReviewProductWritingRequest request,
            @RequestPart(value = "documents", required = false) List<MultipartFile> documents
    ){
        return ResponseUtils.createdGenericResponse(
                reviewProductServiceContract.createReviewProduct(request, documents),
                "The Review Product creation has been successfully"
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
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteReviewProduct(@PathVariable(name = "reviewProductId") String reviewProductId){
        return ResponseUtils.<Boolean>okGenericResponse(
                reviewProductServiceContract.deleteReviewProduct(reviewProductId),
                "The Review Product deletion has been successfully"
        );
    }

    @DeleteMapping("/document/{reviewProductDocumentId}")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteReviewProductDocument(@PathVariable(name = "reviewProductDocumentId") String reviewProductDocumentId){
        return ResponseUtils.<Boolean>okGenericResponse(
                reviewProductServiceContract.deleteReviewProductDocument(reviewProductDocumentId),
                "The Review Product Document deletion has been successfully"
        );
    }

    @PostMapping("/{reviewProductId}/document/add")
    public ResponseEntity<GenericRestApiResponse<ReviewProductBasicResponse>> addReviewProductDocument(
            @RequestPart("documents") List<MultipartFile> documents,
            @PathVariable (name = "reviewProductId") String reviewProductId){
        return ResponseUtils.<ReviewProductBasicResponse>createdGenericResponse(
                reviewProductServiceContract.addReviewProductDocument(documents, reviewProductId),
                "The Review Product Document add has been successfully"
        );
    }

    @DeleteMapping("/{reviewProductId}/document/clear")
    public ResponseEntity<GenericRestApiResponse<Boolean>> clearReviewProductDocument(@PathVariable(name = "reviewProductId") String reviewProductId){
        return ResponseUtils.<Boolean>okGenericResponse(
                reviewProductServiceContract.clearReviewProductDocuments( reviewProductId),
                "The Review Product Document clearing has been successfully"
        );
    }

    @GetMapping("/document/view/{fileName}")
    public ResponseEntity<Resource> viewReviewProductDocumentView(@PathVariable(name = "fileName") String fileName){
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .body(reviewProductServiceContract.viewReviewProductDocument(fileName));
    }
}
