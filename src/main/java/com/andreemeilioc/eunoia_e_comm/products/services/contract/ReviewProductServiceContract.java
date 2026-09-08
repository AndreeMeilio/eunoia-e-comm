package com.andreemeilioc.eunoia_e_comm.products.services.contract;

import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ReviewProductWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ReviewProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ReviewProductWithDocumentResponse;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ReviewProductServiceContract {

    Page<ReviewProductWithDocumentResponse> getAllReviewProduct(
            String productId,
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    );

    ReviewProductWithDocumentResponse getDetailReviewProduct(String reviewProductId);

    ReviewProductWithDocumentResponse createReviewProduct(String productId, ReviewProductWritingRequest request, List<MultipartFile> documents);

    ReviewProductWithDocumentResponse updateReviewProduct(ReviewProductWritingRequest request, String reviewProductId);

    Boolean deleteReviewProduct(String reviewProductId);

    ReviewProductWithDocumentResponse addReviewProductDocument(List<MultipartFile> documents, String reviewProductId);

    Boolean deleteReviewProductDocument(String reviewProductDocumentId);

    Boolean clearReviewProductDocuments(String reviewProductId);

    Resource viewReviewProductDocument(String fileName);

}
