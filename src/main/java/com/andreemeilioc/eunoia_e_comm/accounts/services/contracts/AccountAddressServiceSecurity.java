package com.andreemeilioc.eunoia_e_comm.accounts.services.contracts;

import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountAddressRepository;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AccountAddressServiceSecurity {
    @Autowired
    private AuthUtils authUtils;
    @Autowired
    private AccountAddressRepository accountAddressRepository;

    public boolean checkForOwnership(String addressId){
        return accountAddressRepository.existsByIdAndAccountId(addressId, authUtils.getActiveAccountId());
    }
}
