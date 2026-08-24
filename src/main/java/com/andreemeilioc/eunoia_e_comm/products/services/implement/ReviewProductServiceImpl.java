package com.andreemeilioc.eunoia_e_comm.products.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.products.mappers.ReviewProductMapper;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ReviewProductWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ReviewProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ReviewProductWithDocumentResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.ReviewProduct;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.ReviewProductDocuments;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductRepository;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ReviewProductDocumentRepository;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ReviewProductRepository;
import com.andreemeilioc.eunoia_e_comm.products.services.contract.ReviewProductServiceContract;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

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
    @Autowired
    private ReviewProductDocumentRepository reviewProductDocumentRepository;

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
    public ReviewProductWithDocumentResponse getDetailReviewProduct(String reviewProductId) {
        return reviewProductMapper.reviewProductEntityToWithDocumentResponse(
                reviewProductRepository.findById(reviewProductId).orElseThrow(
                        () -> new ResourceNotFoundException("Review Product with id " + reviewProductId + " has not been found")
                )
        );
    }

    @Transactional
    @Override
    public ReviewProductWithDocumentResponse createReviewProduct(ReviewProductWritingRequest request) {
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

        if (request.getDocuments() != null && !request.getDocuments().isEmpty()){
            try {
                ReviewProduct finalReviewProduct = reviewProduct;
                List<ReviewProductDocuments> reviewProductDocuments = request.getDocuments().stream().map(document -> new ReviewProductDocuments(document, finalReviewProduct)).toList();

                reviewProduct.setReviewProductDocuments(new HashSet<>(reviewProductDocumentRepository.saveAll(reviewProductDocuments)));
            } catch (Exception ignored){}
        }

        return reviewProductMapper.reviewProductEntityToWithDocumentResponse(reviewProduct);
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

    @Override
    public ReviewProductWithDocumentResponse addReviewProuctDocument(List<String> documents, String reviewProductId) {
        final ReviewProduct reviewProduct = reviewProductRepository.findById(reviewProductId).orElseThrow(
                () -> new ResourceNotFoundException("Review Product with id " + reviewProductId + " has not been found")
        );

        List<ReviewProductDocuments> reviewProductDocuments = documents.stream().map(
                document -> new ReviewProductDocuments(document, reviewProduct)
        ).toList();
        reviewProduct.setReviewProductDocuments(new HashSet<>(reviewProductDocumentRepository.saveAll(reviewProductDocuments)));

        return reviewProductMapper.reviewProductEntityToWithDocumentResponse(reviewProduct);
    }

    @Override
    public Boolean deleteReviewProductDocument(List<String> reviewProductDocumentIds) {
        reviewProductDocumentRepository.deleteReviewProductDocumentByQuery(reviewProductDocumentIds);
        return true;
    }
}
