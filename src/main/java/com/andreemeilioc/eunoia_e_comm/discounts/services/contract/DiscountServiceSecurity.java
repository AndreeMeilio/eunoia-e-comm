package com.andreemeilioc.eunoia_e_comm.discounts.services.contract;

import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.discounts.repositories.DiscountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DiscountServiceSecurity {
    @Autowired
    private DiscountRepository discountRepository;
    @Autowired
    private AuthUtils authUtils;

    public boolean checkForOwnership(String discountId){
        return discountRepository.existsByIdAndSellerId(discountId, authUtils.getActiveAccountId());
    }
}
