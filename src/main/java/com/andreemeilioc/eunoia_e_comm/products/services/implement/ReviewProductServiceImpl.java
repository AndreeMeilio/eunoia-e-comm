package com.andreemeilioc.eunoia_e_comm.products.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.BussinessRequirementInvalidException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.documents.services.contract.DocumentServiceContract;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderStatusEnum;
import com.andreemeilioc.eunoia_e_comm.orders.repositories.OrderItemRepository;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
    private OrderItemRepository orderItemRepository;
    @Autowired
    private ReviewProductDocumentRepository reviewProductDocumentRepository;
    @Autowired
    private DocumentServiceContract documentServiceContract;

    @Value("${spring.app.review-documents.resource.location}")
    private String reviewProductDocumentFolderLocation;
    @Value("${spring.app.max-image-review-per-product}")
    private int maxImageReviewPerProduct;

    @Override
    public Page<ReviewProductWithDocumentResponse> getAllReviewProduct(
            String productId,
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    ) {
        final Product product = productRepository.getReferenceById(productId);
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        final Page<ReviewProduct> reviewProducts = reviewProductRepository.findAllByProduct(pageable, product);

        return reviewProducts.map(reviewProduct -> reviewProductMapper.reviewProductEntityToWithDocumentResponse(reviewProduct));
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
    public ReviewProductWithDocumentResponse createReviewProduct(String productId, ReviewProductWritingRequest request, List<MultipartFile> documents) {
        boolean uploadWithDocument = false;
        if (documents != null && !documents.isEmpty()){
            if (documents.size() > maxImageReviewPerProduct) throw new BussinessRequirementInvalidException("The maximum images file can be upload per review is " + maxImageReviewPerProduct);

            uploadWithDocument = true;
        }

        final Account account = authUtils.getActiveAccount();
        final Product product = productRepository.getReferenceById(productId);

        if (product.getSeller().equals(account))
            throw new BussinessRequirementInvalidException("You cannot add review product to your own product");
        if (!orderItemRepository.existsByOrderAccountAndOrderOrderStatusAndProductId(account, OrderStatusEnum.COMPLETED, product.getId()))
            throw new BussinessRequirementInvalidException("You have not yet purchase or completed order for this product");
        if (reviewProductRepository.existsByAccountAndProduct(account, product))
            throw new BussinessRequirementInvalidException("You already add review to this product, use update review instead");

        ReviewProduct reviewProduct = new ReviewProduct(
                request.getRating(),
                request.getComment()
        );
        reviewProduct.setProduct(product);
        reviewProduct.setAccount(account);
        reviewProduct = reviewProductRepository.save(reviewProduct);

        if (uploadWithDocument){
            try {
                List<ReviewProductDocuments> reviewProductDocuments = new ArrayList<>();

                for (MultipartFile file : documents){
                    Path reviewProductDocumentPath = documentServiceContract.uploadFileDocument(file, reviewProductDocumentFolderLocation, reviewProduct.getId());
                    if (reviewProductDocumentPath != null){
                        reviewProductDocuments.add(new ReviewProductDocuments(reviewProductDocumentPath.getFileName().toString(), reviewProduct));
                    }
                }

                reviewProduct.setReviewProductDocuments(new HashSet<>(reviewProductDocumentRepository.saveAll(reviewProductDocuments)));
            } catch (IOException ignored){
                throw new BussinessRequirementInvalidException("The review creation failed because of the upload images");
            }
        }

        return reviewProductMapper.reviewProductEntityToWithDocumentResponse(reviewProduct);
    }

    @Transactional
    @Override
    public ReviewProductWithDocumentResponse updateReviewProduct(ReviewProductWritingRequest request, String reviewProductId) {
        final Account account = authUtils.getActiveAccount();
        ReviewProduct reviewProduct = reviewProductRepository.findById(reviewProductId).orElseThrow(
                () -> new ResourceNotFoundException("Review Product with id " + reviewProductId + " has not been found")
        );
        if (!reviewProduct.getAccount().equals(account))
            throw new BussinessRequirementInvalidException("You are forbidden to update this review product");

        reviewProduct.setRating(request.getRating());
        reviewProduct.setComment(request.getComment());

        return reviewProductMapper.reviewProductEntityToWithDocumentResponse(reviewProduct);
    }

    @Override
    public Boolean deleteReviewProduct(String reviewProductId) {
        final Account account = authUtils.getActiveAccount();
        ReviewProduct reviewProduct = reviewProductRepository.findById(reviewProductId).orElseThrow(
                () -> new ResourceNotFoundException("Review Product with id " + reviewProductId + " has not been found")
        );
        if (!reviewProduct.getAccount().equals(account))
            throw new BussinessRequirementInvalidException("You are forbidden to update this review product");

        if (reviewProduct.getReviewProductDocuments() != null && !reviewProduct.getReviewProductDocuments().isEmpty()){
            for (ReviewProductDocuments document : reviewProduct.getReviewProductDocuments()){
                Path path = Paths.get(reviewProductDocumentFolderLocation, document.getDocument());

                try {
                    documentServiceContract.deleteFileDocument(path.toString());
                } catch (IOException ignored){}
            }
        }

        reviewProductRepository.delete(reviewProduct);
        return true;
    }

    @Override
    public ReviewProductWithDocumentResponse addReviewProductDocument(List<MultipartFile> documents, String reviewProductId) {
        final Account account = authUtils.getActiveAccount();
        final ReviewProduct reviewProduct = reviewProductRepository.findById(reviewProductId).orElseThrow(
                () -> new ResourceNotFoundException("Review Product with id " + reviewProductId + " has not been found")
        );
        if (!reviewProduct.getAccount().equals(account))
            throw new BussinessRequirementInvalidException("You are forbidden to update this review product");

        final int allowedSizeImageToUpload = maxImageReviewPerProduct - reviewProduct.getReviewProductDocuments().size();
        if (documents != null && !documents.isEmpty()){
            if (documents.size() > allowedSizeImageToUpload) throw new BussinessRequirementInvalidException("The maximum images file can be upload per review is "+ maxImageReviewPerProduct +". The review has already " + reviewProduct.getReviewProductDocuments().size() + " images");

            try {
                List<ReviewProductDocuments> reviewProductDocuments = new ArrayList<>();

                for (MultipartFile file : documents){
                    Path reviewProductDocumentPath = documentServiceContract.uploadFileDocument(file, reviewProductDocumentFolderLocation, reviewProduct.getId());
                    if (reviewProductDocumentPath != null){
                        reviewProductDocuments.add(new ReviewProductDocuments(reviewProductDocumentPath.getFileName().toString(), reviewProduct));
                    }
                }

                reviewProduct.getReviewProductDocuments().addAll(reviewProductDocumentRepository.saveAll(reviewProductDocuments));
            } catch (IOException ignored){
                throw new BussinessRequirementInvalidException("The review document addition failed because of the upload images");
            }
        }

        return reviewProductMapper.reviewProductEntityToWithDocumentResponse(reviewProduct);
    }

    @Transactional
    @Override
    public Boolean deleteReviewProductDocument(String reviewProductDocumentId) {
        final Account account = authUtils.getActiveAccount();
        final ReviewProductDocuments reviewProductDocument = reviewProductDocumentRepository.findById(reviewProductDocumentId).orElseThrow(
                () -> new ResourceNotFoundException("Review Product Document with id " + reviewProductDocumentId + " has not found")
        );
        if (!reviewProductDocument.getReviewProduct().getAccount().equals(account))
            throw new BussinessRequirementInvalidException("You are forbidden to update this review product");

        try {
            Path path = Paths.get(reviewProductDocumentFolderLocation, reviewProductDocument.getDocument());
            documentServiceContract.deleteFileDocument(path.toString());
        } catch (IOException ignored){}

        reviewProductDocumentRepository.deleteReviewProductDocumentByQuery(List.of(reviewProductDocument.getId()));
        return true;
    }

    @Transactional
    @Override
    public Boolean clearReviewProductDocuments(String reviewProductId) {
        final Account account = authUtils.getActiveAccount();
        ReviewProduct reviewProduct = reviewProductRepository.findById(reviewProductId).orElseThrow(
                () -> new ResourceNotFoundException("Review Product with id " + reviewProductId + " has not been found")
        );
        if (!reviewProduct.getAccount().equals(account))
            throw new BussinessRequirementInvalidException("You are forbidden to update this review product");

        if (reviewProduct.getReviewProductDocuments() != null && !reviewProduct.getReviewProductDocuments().isEmpty()){
            for (ReviewProductDocuments document : reviewProduct.getReviewProductDocuments()){
                Path path = Paths.get(reviewProductDocumentFolderLocation, document.getDocument());

                try {
                    documentServiceContract.deleteFileDocument(path.toString());
                } catch (IOException ignored){}
            }

            reviewProduct.getReviewProductDocuments().clear();
        }

        return true;
    }

    @Override
    public Resource viewReviewProductDocument(String fileName) {
        Path filePath = Paths.get(reviewProductDocumentFolderLocation).resolve(Paths.get(fileName));

        Resource resource = null;
        try {
            resource = documentServiceContract.viewFileDocument(filePath.toString());
        } catch (IOException ignored){}

        return resource;
    }
}
