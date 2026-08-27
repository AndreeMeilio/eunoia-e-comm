package com.andreemeilioc.eunoia_e_comm.products.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.discounts.mappers.DiscountMapper;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses.DiscountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.DiscountValueTypeEnum;
import com.andreemeilioc.eunoia_e_comm.products.mappers.ProductMapper;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductStatusUpdateRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductCalculatedDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductWithDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Category;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.ProductStatusEnum;
import com.andreemeilioc.eunoia_e_comm.products.repositories.CategoryRepository;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductRepository;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductSpecification;
import com.andreemeilioc.eunoia_e_comm.products.services.contract.ProductServiceContract;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ProductServiceImpl implements ProductServiceContract {

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private DiscountMapper discountMapper;
    @Autowired
    private AuthUtils authUtils;

    @Override
    public Page<ProductBasicResponse> getAllProducts(Integer page, Integer size, String sortBy, String sortOrder, String categoryName, String key) {
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        final Specification<Product> spec = Specification
                .where(ProductSpecification.productCategoryName(categoryName))
                .and(ProductSpecification.productSearchProductName(key));

        final Page<Product> products = productRepository.findAll(spec, pageable);

        return products.map(product -> productMapper.productEntityToBasicResponse(product));
    }

    @Override
    public Page<ProductBasicResponse> getAllProductBySeller(Integer page, Integer size, String sortBy, String sortOrder, String categoryName, String key) {
        final Account account = authUtils.getActiveAccount();

        final Specification<Product> spec = Specification
                .where(ProductSpecification.productCategoryName(categoryName))
                .and(ProductSpecification.productSearchProductName(key))
                .and(ProductSpecification.productBySeller(account));
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        final Page<Product> products = productRepository.findAll(spec, pageable);

        return products.map(product -> productMapper.productEntityToBasicResponse(product));
    }

    @Override
    public ProductBasicResponse getDetailProduct(String productId) {
        return productMapper.productEntityToBasicResponse(
                productRepository.findById(productId).orElseThrow(
                        () -> new ResourceNotFoundException("Product with id " + productId + " has not been found")
                )
        );
    }

    @Override
    public ProductBasicResponse createProduct(ProductWritingRequest request) {
        final Account account = authUtils.getActiveAccount();

        Product product = productMapper.productWritingRequestToEntity(request);
        product.setSeller(account);

        if (request.getCategoryId() != null){
            try {
                Category category = categoryRepository.findById(request.getCategoryId()).orElseThrow();

                product.setCategory(category);
            } catch (Exception ignored){}
        }

        return productMapper.productEntityToBasicResponse(productRepository.save(product));
    }

    @Transactional
    @Override
    public ProductBasicResponse updateProduct(ProductWritingRequest request, String productId) {
        Product product = productRepository.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("Product with id " + productId + " has not been found")
        );
        product.setProductName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setUnitPrice(request.getUnitPrice());
        product.setStock(request.getStock());
        product.setImage(request.getImage());

        try {
            Category category = categoryRepository.findById(request.getCategoryId()).orElseThrow();

            product.setCategory(category);
        } catch (Exception ignored){}

        return productMapper.productEntityToBasicResponse(product);
    }

    @Override
    public Boolean deleteProduct(String productId) {
        final Product product = productRepository.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("Product with id " + productId + " has not been found")
        );
        productRepository.delete(product);

        return true;
    }

    @Transactional
    @Override
    public ProductBasicResponse updateProductStatus(ProductStatusUpdateRequest request) {
        Product product = productRepository.findById(request.getProductId()).orElseThrow(
                () -> new ResourceNotFoundException("Product with id " + request.getProductId() + " has not been found")
        );
        product.setStatus(ProductStatusEnum.valueOf(request.getStatus()));

        return productMapper.productEntityToBasicResponse(product);
    }
}
