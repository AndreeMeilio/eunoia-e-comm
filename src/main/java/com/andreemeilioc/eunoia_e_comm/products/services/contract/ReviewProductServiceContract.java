package com.andreemeilioc.eunoia_e_comm.products.services.contract;

import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ReviewProductWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ReviewProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ReviewProductWithDocumentResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ReviewProductServiceContract {

    Page<ReviewProductBasicResponse> getAllReviewProduct(
            String productId,
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    );

    ReviewProductWithDocumentResponse getDetailReviewProduct(String reviewProductId);

    ReviewProductWithDocumentResponse createReviewProduct(ReviewProductWritingRequest request);

    ReviewProductBasicResponse updateReviewProduct(ReviewProductWritingRequest request, String reviewProductId);

    Boolean deleteReviewProduct(String reviewProductId);

    ReviewProductWithDocumentResponse addReviewProuctDocument(List<String> documents, String reviewProductId);

    Boolean deleteReviewProductDocument(List<String> reviewProductDocumentIds);

}
