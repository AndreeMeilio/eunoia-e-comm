package com.andreemeilioc.eunoia_e_comm.wishlists.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.BussinessRequirementInvalidException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.models.enums.ProductStatusEnum;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductRepository;
import com.andreemeilioc.eunoia_e_comm.wishlists.mappers.WishlistMapper;
import com.andreemeilioc.eunoia_e_comm.wishlists.models.dtos.requests.WishlistWritingRequest;
import com.andreemeilioc.eunoia_e_comm.wishlists.models.dtos.responses.WishlistBasicResponse;
import com.andreemeilioc.eunoia_e_comm.wishlists.models.entities.Wishlist;
import com.andreemeilioc.eunoia_e_comm.wishlists.repositories.WishlistRepository;
import com.andreemeilioc.eunoia_e_comm.wishlists.services.contract.WishlistServiceContract;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
@Service
public class WishlistServiceImpl implements WishlistServiceContract {

    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final WishlistMapper wishlistMapper;
    private final AuthUtils authUtils;

    @Override
    public List<WishlistBasicResponse> getAllAccountWishlist() {
        final Account account = authUtils.getActiveAccount();

        final Set<Wishlist> wishlists = wishlistRepository.findAllByAccountQuery(account);
        return wishlists.stream().map(wishlistMapper::wishlistEntityToBasicResponse).toList();
    }

    @Override
    public WishlistBasicResponse addProductToWishlist(WishlistWritingRequest request) {
        final Account account = authUtils.getActiveAccount();
        final Product product = productRepository.getReferenceById(request.getProductId());
        if (product.getStatus().equals(ProductStatusEnum.DEACTIVATED)) throw new BussinessRequirementInvalidException("This product status is deactivated, you can't add it to wishlist");

        Wishlist wishlist = new Wishlist(
                account, product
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
