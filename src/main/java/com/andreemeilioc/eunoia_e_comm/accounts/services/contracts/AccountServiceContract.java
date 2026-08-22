package com.andreemeilioc.eunoia_e_comm.accounts.services.contracts;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountRegisterRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountBasicResponse;

public interface AccountServiceContract {
    AccountBasicResponse registerAccount(AccountRegisterRequest request);
}
