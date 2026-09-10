package com.andreemeilioc.eunoia_e_comm.products.services.contract;

import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductImageRepository;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ProductServiceSecurity {
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private ProductImageRepository productImageRepository;
    @Autowired
    private AuthUtils authUtils;

    public boolean checkForOwnership(String productId){
        return productRepository.existsByIdAndSellerId(productId, authUtils.getActiveAccountId());
    }

    public boolean checkForOwnershipImage(String productImageId){
        return productImageRepository.existsByIdAndProductAccountId(productImageId, authUtils.getActiveAccountId());
    }
}
