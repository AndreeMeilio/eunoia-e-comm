package com.andreemeilioc.eunoia_e_comm.accounts.services.contracts;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountProfileWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileBasicReadingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileWritingResponse;

public interface AccountProfileServiceContract {
    AccountProfileWritingResponse createAccountProfile(AccountProfileWritingRequest accountProfileRequest, String accountId);

    AccountProfileBasicReadingResponse getDetailAccountProfile(String accountId);

    AccountProfileWritingResponse updateAccountProfile(AccountProfileWritingRequest accountProfileRequest, String accountId);

    Boolean deleteAccountProfile(String accountId);
}
