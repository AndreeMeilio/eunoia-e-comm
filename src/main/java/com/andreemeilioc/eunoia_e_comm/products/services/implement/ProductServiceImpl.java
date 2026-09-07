package com.andreemeilioc.eunoia_e_comm.products.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.RoleNameEnum;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountRepository;
import com.andreemeilioc.eunoia_e_comm.carts.repositories.CartItemRepository;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.BussinessRequirementInvalidException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.discounts.mappers.DiscountMapper;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses.DiscountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.DiscountValueTypeEnum;
import com.andreemeilioc.eunoia_e_comm.documents.services.contract.DocumentServiceContract;
import com.andreemeilioc.eunoia_e_comm.products.mappers.ProductMapper;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductStatusUpdateRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductCalculatedDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductWithDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.*;
import com.andreemeilioc.eunoia_e_comm.products.repositories.CategoryRepository;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductImageRepository;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductRepository;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductSpecification;
import com.andreemeilioc.eunoia_e_comm.products.services.contract.ProductServiceContract;
import com.andreemeilioc.eunoia_e_comm.wishlists.repositories.WishlistRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;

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
    private AccountRepository accountRepository;
    @Autowired
    private WishlistRepository wishlistRepository;
    @Autowired
    private AuthUtils authUtils;
    @Autowired
    private ProductImageRepository productImageRepository;
    @Autowired
    private DocumentServiceContract documentServiceContract;
    @Autowired
    private CartItemRepository cartItemRepository;

    @Value("${spring.app.products.resource.location}")
    private String productUploadDir;
    @Value("${spring.app.max-image-upload-per-product}")
    private Integer maxImagePerProduct;

    @Override
    public Page<ProductBasicResponse> getAllProducts(Integer page, Integer size, String sortBy, String sortOrder, String categoryName, String sellerId, String key) {
        final Account account = authUtils.getActiveAccount();
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        Optional<Account> seller = Optional.empty();
        if (sellerId != null){
            seller = accountRepository.findById(sellerId);
        }

        Specification<Product> spec = Specification
                .where(ProductSpecification.productCategoryName(categoryName))
                .and(ProductSpecification.productSearchProductName(key))
                .and(ProductSpecification.productBySeller(seller.get()));

        if (account.getAccountRoles().stream().noneMatch(role -> role.getRoleName().equals(RoleNameEnum.ROLE_SELLER) || role.getRoleName().equals(RoleNameEnum.ROLE_ADMIN))){
            spec = spec.and(ProductSpecification.statusActivationProduct(ProductStatusEnum.ACTIVE));
        }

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

    @Transactional
    @Override
    public ProductBasicResponse createProduct(ProductWritingRequest request, List<MultipartFile> images) {
        boolean uploadWithImage = false;
        if (images != null && !images.isEmpty()){
            if (images.size() > maxImagePerProduct) throw new BussinessRequirementInvalidException("The maximum images file can be upload per product is " + maxImagePerProduct);
            uploadWithImage = true;
        }

        final Account account = authUtils.getActiveAccount();
        if (account.getAccountRoles().stream().noneMatch(role -> role.getRoleName().equals(RoleNameEnum.ROLE_SELLER)))
            throw new BussinessRequirementInvalidException("You are forbidden to execute this service");

        final Category category = categoryRepository.findById(request.getCategoryId()).orElseThrow(
                () -> new ResourceNotFoundException("Category with id " + request.getCategoryId() + " has not found")
        );
        Product product = productMapper.productWritingRequestToEntity(request);
        product.setSeller(account);
        product.setCategory(category);
        product = productRepository.save(product);

        if (uploadWithImage){
            try {
                List<ProductImage> productImages = new ArrayList<>();

                for (MultipartFile file : images){
                    Path imageProductPath = documentServiceContract.uploadFileDocument(file, productUploadDir, product.getId());
                    if (imageProductPath != null){
                        productImages.add(new ProductImage(
                                null,
                                imageProductPath.getFileName().toString(),
                                null,
                                null,
                                product
                        ));
                    }
                }

                product.setImages(new HashSet<>(productImageRepository.saveAll(productImages)));
            } catch (IOException ignored){
                throw new BussinessRequirementInvalidException("the Product creation failed when uploading the images");
            }
        }

        return productMapper.productEntityToBasicResponse(product);
    }

    @Transactional
    @Override
    public ProductBasicResponse updateProduct(ProductWritingRequest request, String productId) {
        final Account account = authUtils.getActiveAccount();
        final Category category = categoryRepository.findById(request.getCategoryId()).orElseThrow(
                () -> new ResourceNotFoundException("Category with id " + request.getCategoryId() + " has not found")
        );
        Product product = productRepository.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("Product with id " + productId + " has not been found")
        );
        checkForTheProductOwnerShip(account, product);

        product.setProductName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setUnitPrice(request.getUnitPrice());
        product.setCategory(category);

        return productMapper.productEntityToBasicResponse(product);
    }

    @Transactional
    @Override
    public Boolean deleteProduct(String productId) {
        final Account account = authUtils.getActiveAccount();
        final Product product = productRepository.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("Product with id " + productId + " has not been found")
        );
        checkForTheProductOwnerShip(account, product);

        if (product.getImages() != null && !product.getImages().isEmpty()){
            for (ProductImage image : product.getImages()){
                Path path = Paths.get(productUploadDir, image.getProductImage());
                try {
                    documentServiceContract.deleteFileDocument(path.toString());
                } catch (IOException ignored){}
            }
        }

        wishlistRepository.deleteByProduct(product);
        cartItemRepository.deleteCartItemWithSpecificProduct(product);
        productRepository.delete(product);
        return true;
    }

    @Transactional
    @Override
    public ProductBasicResponse updateProductStatus(ProductStatusUpdateRequest request) {
        final Account account = authUtils.getActiveAccount();
        Product product = productRepository.findById(request.getProductId()).orElseThrow(
                () -> new ResourceNotFoundException("Product with id " + request.getProductId() + " has not been found")
        );
        checkForTheProductOwnerShip(account, product);

        product.setStatus(ProductStatusEnum.valueOf(request.getStatus()));
        if (product.getStatus().equals(ProductStatusEnum.DEACTIVATED)){
            wishlistRepository.deleteByProduct(product);
            cartItemRepository.deleteCartItemWithSpecificProduct(product);
        }

        return productMapper.productEntityToBasicResponse(product);
    }

    @Transactional
    @Override
    public ProductBasicResponse addProductImages(List<MultipartFile> images, String productId) {
        final Account account = authUtils.getActiveAccount();
        final Product product = productRepository.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("Product with id " + productId + " has not been found")
        );
        checkForTheProductOwnerShip(account, product);

        final int allowedSizeImageToUpload = maxImagePerProduct - product.getImages().size();

        if (images != null && !images.isEmpty()){
            if (images.size() > allowedSizeImageToUpload) throw new BussinessRequirementInvalidException("The maximum images file can be upload per product is "+ maxImagePerProduct +". The product has already " + product.getImages().size() + " images");

            try {
                List<ProductImage> productImages = new ArrayList<>();
                for (MultipartFile file : images){
                    Path imageProductPath = documentServiceContract.uploadFileDocument(file, productUploadDir, product.getId());
                    if (imageProductPath != null){
                        productImages.add(new ProductImage(
                                null,
                                imageProductPath.getFileName().toString(),
                                null,
                                null,
                                product
                        ));
                    }
                }

                product.getImages().addAll(new HashSet<>(productImageRepository.saveAll(productImages)));
            } catch (IOException ignored){
                throw new BussinessRequirementInvalidException("the Product creation failed when uploading the images");
            }
        }

        return productMapper.productEntityToBasicResponse(product);
    }

    @Override
    public Boolean deleteProductImage(String productImageId) {
        final Account account = authUtils.getActiveAccount();
        final ProductImage productImage = productImageRepository.findById(productImageId).orElseThrow(
                () -> new ResourceNotFoundException("Product image with id " + productImageId + " has not found")
        );
        checkForTheProductOwnerShip(account, productImage.getProduct());

        try {
            Path path = Paths.get(productUploadDir, productImage.getProductImage());
            documentServiceContract.deleteFileDocument(path.toString());
        } catch (IOException ignored){}

        productImageRepository.delete(productImage);

        return true;
    }

    @Transactional
    @Override
    public Boolean clearProductImages(String productId) {
        final Account account = authUtils.getActiveAccount();
        final Product product = productRepository.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("Product with id " + productId + " has not found")
        );
        checkForTheProductOwnerShip(account, product);

        if (product.getImages() != null && !product.getImages().isEmpty()){
            for (ProductImage productImage: product.getImages()){
                try {
                    Path path = Paths.get(productUploadDir, productImage.getProductImage());
                    documentServiceContract.deleteFileDocument(path.toString());
                } catch (IOException ignored){}
            }
        }

        Objects.requireNonNull(product.getImages()).clear();

        return true;
    }

    @Override
    public Resource viewProductImages(String fileName) {
        Path filePath = Paths.get(productUploadDir).resolve(Paths.get(fileName));

        Resource resource = null;
        try {
            resource = documentServiceContract.viewFileDocument(filePath.toString());
        } catch (IOException ignored){}

        return resource;
    }

    private void checkForTheProductOwnerShip(Account seller, Product product){
        if (seller.getAccountRoles().stream().noneMatch(role -> role.getRoleName().equals(RoleNameEnum.ROLE_SELLER)))
            throw new BussinessRequirementInvalidException("You are forbidden to execute this service");
        if (!product.getSeller().equals(seller))
            throw new BussinessRequirementInvalidException("You are forbidden to execute this service");
    }
}
