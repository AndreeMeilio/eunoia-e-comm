package com.andreemeilioc.eunoia_e_comm.accounts.services.contracts;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountProfileWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.AccountProfile;

public interface AccountProfileServiceContract {
    AccountProfileWritingResponse createAccountProfile(AccountProfileWritingRequest accountProfileRequest, String accountId);

    AccountProfileBasicResponse getDetailAccountProfile(String accountId);

    AccountProfileWritingResponse updateAccountProfile(AccountProfileWritingRequest accountProfileRequest, String accountId);

    Boolean deleteAccountProfile(String accountId);

    AccountProfile checkAndGetAccountProfileExistence(Account account);
}
