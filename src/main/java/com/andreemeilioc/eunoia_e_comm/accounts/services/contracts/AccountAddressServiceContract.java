package com.andreemeilioc.eunoia_e_comm.accounts.services.contracts;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountAddressWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressWritingResponse;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
import org.springframework.data.domain.Page;

public interface AccountAddressServiceContract {
    Page<AccountAddressBasicResponse> getAllAccountAddress(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder,
            String key
    ) throws JwtTokenException;
    AccountAddressWritingResponse createAccountAddress(AccountAddressWritingRequest request) throws JwtTokenException;
    AccountAddressBasicResponse getDetailAccountAddress(String accountAddressId);
    AccountAddressWritingResponse updateAccountAddress(AccountAddressWritingRequest request, String accountAddressId);
    Boolean deleteAccountAddress(String accountAddressId);
    AccountAddressBasicResponse updateDefaultAccountAddress(String accountAddressId) throws JwtTokenException;
}
