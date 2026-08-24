package com.andreemeilioc.eunoia_e_comm.products.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.products.mappers.ReviewProductMapper;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ReviewProductWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ReviewProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.ReviewProduct;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductRepository;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ReviewProductRepository;
import com.andreemeilioc.eunoia_e_comm.products.services.contract.ReviewProductServiceContract;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ReviewProductServiceImpl implements ReviewProductServiceContract {
    @Autowired
    private AuthUtils authUtils;
    @Autowired
    private ReviewProductRepository reviewProductRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private ReviewProductMapper reviewProductMapper;

    @Override
    public Page<ReviewProductBasicResponse> getAllReviewProduct(
            String productId,
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    ) {
        final Product product = productRepository.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("Product with id " + productId + " has not been found")
        );
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        final Page<ReviewProduct> reviewProducts = reviewProductRepository.findAllByProduct(pageable, product);

        return reviewProducts.map(reviewProduct -> reviewProductMapper.reviewProductEntityToBasicResponse(reviewProduct));
    }

    @Override
    public ReviewProductBasicResponse getDetailReviewProduct(String reviewProductId) {
        return reviewProductMapper.reviewProductEntityToBasicResponse(
                reviewProductRepository.findById(reviewProductId).orElseThrow(
                        () -> new ResourceNotFoundException("Review Product with id " + reviewProductId + " has not been found")
                )
        );
    }

    @Override
    public ReviewProductBasicResponse createReviewProduct(ReviewProductWritingRequest request) {
        final Account account = authUtils.getActiveAccount();
        final Product product = productRepository.findById(request.getProductId()).orElseThrow(
                () -> new ResourceNotFoundException("Product with id " + request.getProductId() + " has not been found")
        );

        ReviewProduct reviewProduct = new ReviewProduct(
                request.getRating(),
                request.getComment()
        );
        reviewProduct.setProduct(product);
        reviewProduct.setAccount(account);
        reviewProduct = reviewProductRepository.save(reviewProduct);

        return reviewProductMapper.reviewProductEntityToBasicResponse(reviewProduct);
    }

    @Transactional
    @Override
    public ReviewProductBasicResponse updateReviewProduct(ReviewProductWritingRequest request, String reviewProductId) {
        ReviewProduct reviewProduct = reviewProductRepository.findById(reviewProductId).orElseThrow(
                () -> new ResourceNotFoundException("Review Product with id " + reviewProductId + " has not been found")
        );
        reviewProduct.setRating(request.getRating());
        reviewProduct.setComment(request.getComment());

        return reviewProductMapper.reviewProductEntityToBasicResponse(reviewProduct);
    }

    @Override
    public Boolean deleteReviewProduct(String reviewProductId) {
        ReviewProduct reviewProduct = reviewProductRepository.findById(reviewProductId).orElseThrow(
                () -> new ResourceNotFoundException("Review Product with id " + reviewProductId + " has not been found")
        );
        reviewProductRepository.delete(reviewProduct);

        return true;
    }
}
