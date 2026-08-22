package com.andreemeilioc.eunoia_e_comm.accounts.services.contracts;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountAddressWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressWritingResponse;
import org.springframework.data.domain.Page;

public interface AccountAddressServiceContract {
    Page<AccountAddressBasicResponse> getAllAccountAddress(
            String accountId,
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    );
    AccountAddressWritingResponse createAccountAddress(AccountAddressWritingRequest request, String accountId);
    AccountAddressBasicResponse getDetailAccountAddress(String accountAddressId);
    AccountAddressWritingResponse updateAccountAddress(AccountAddressWritingRequest request, String accountAddressId);
    Boolean deleteAccountAddress(String accountAddressId);
    AccountAddressBasicResponse updateDefaultAccountAddress(String accountId, String accountAddressId);
}
