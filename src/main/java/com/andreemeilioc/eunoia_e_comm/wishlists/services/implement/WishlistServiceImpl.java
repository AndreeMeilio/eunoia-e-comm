package com.andreemeilioc.eunoia_e_comm.wishlists.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Role;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.BussinessRequirementInvalidException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.ProductStatusEnum;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductRepository;
import com.andreemeilioc.eunoia_e_comm.wishlists.mappers.WishlistMapper;
import com.andreemeilioc.eunoia_e_comm.wishlists.models.dtos.requests.WishlistWritingRequest;
import com.andreemeilioc.eunoia_e_comm.wishlists.models.dtos.responses.WishlistBasicResponse;
import com.andreemeilioc.eunoia_e_comm.wishlists.models.entities.Wishlist;
import com.andreemeilioc.eunoia_e_comm.wishlists.repositories.WishlistRepository;
import com.andreemeilioc.eunoia_e_comm.wishlists.repositories.WishlistSpecification;
import com.andreemeilioc.eunoia_e_comm.wishlists.services.contract.WishlistServiceContract;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class WishlistServiceImpl implements WishlistServiceContract {
    @Autowired
    private WishlistRepository wishlistRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private WishlistMapper wishlistMapper;
    @Autowired
    private AuthUtils authUtils;

    @Override
    public Page<WishlistBasicResponse> getAllAccountWishlist(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    ) {
        final Account account = authUtils.getActiveAccount();
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        final Specification<Wishlist> spec = Specification.where(WishlistSpecification.accountEquals(account));

        final Page<Wishlist> wishlists = wishlistRepository.findAll(spec, pageable);

        return wishlists.map(wishlist -> wishlistMapper.wishlistEntityToBasicResponse(wishlist));
    }

    @Override
    public WishlistBasicResponse addProductToWishlist(WishlistWritingRequest request) {
        final Account account = authUtils.getActiveAccount();
        final Product product = productRepository.getReferenceById(request.getProductId());
        if (product.getStatus().equals(ProductStatusEnum.DEACTIVATED)) throw new BussinessRequirementInvalidException("This product status is deactivated, you can't add it to wishlist");

        Wishlist wishlist = new Wishlist(
                null, account, product
        );

        return wishlistMapper.wishlistEntityToBasicResponse(wishlistRepository.save(wishlist));
    }

    @Override
    public Boolean removeProductToWishlist(WishlistWritingRequest request) {
        final Account account = authUtils.getActiveAccount();
        final Product product = productRepository.getReferenceById(request.getProductId());

        wishlistRepository.deleteByAccountAndProduct(account, product);

        return true;
    }
}
