package com.andreemeilioc.eunoia_e_comm.products.services.contract;

import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ReviewProductDocumentRepository;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ReviewProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ReviewProductServiceSecurity {
    @Autowired
    private AuthUtils authUtils;
    @Autowired
    private ReviewProductRepository reviewProductRepository;
    @Autowired
    private ReviewProductDocumentRepository reviewProductDocumentRepository;

    public boolean checkForOwnership(String reviewProductId){
        return reviewProductRepository.existsByIdAndAccountId(reviewProductId, authUtils.getActiveAccountId());
    }

    public boolean checkForOwnershipDocument(String reviewProductDocumentId){
        return reviewProductDocumentRepository.existsByIdAndReviewProductAccountId(reviewProductDocumentId, authUtils.getActiveAccountId());
    }
}
