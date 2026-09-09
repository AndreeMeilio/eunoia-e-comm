package com.andreemeilioc.eunoia_e_comm.accounts.services.contracts;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;

public interface TokenBlacklistedServiceContract {
    void addTokenIntoBlacklisted(String token);
    boolean checkForTokenBlacklisted(String accountId, String token);
}
