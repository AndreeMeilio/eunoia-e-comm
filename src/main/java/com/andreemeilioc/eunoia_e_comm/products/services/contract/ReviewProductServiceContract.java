package com.andreemeilioc.eunoia_e_comm.products.services.contract;

import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ReviewProductWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ReviewProductBasicResponse;
import org.springframework.data.domain.Page;

public interface ReviewProductServiceContract {

    Page<ReviewProductBasicResponse> getAllReviewProduct(
            String productId,
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    );

    ReviewProductBasicResponse getDetailReviewProduct(String reviewProductId);

    ReviewProductBasicResponse createReviewProduct(ReviewProductWritingRequest request);

    ReviewProductBasicResponse updateReviewProduct(ReviewProductWritingRequest request, String reviewProductId);

    Boolean deleteReviewProduct(String reviewProductId);

}
