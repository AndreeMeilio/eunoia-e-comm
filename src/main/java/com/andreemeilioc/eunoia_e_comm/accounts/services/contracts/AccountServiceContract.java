package com.andreemeilioc.eunoia_e_comm.accounts.services.contracts;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountLoginRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountRegisterRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.RoleWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountEssentialAuthResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountRoleWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.RoleNameEnum;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface AccountServiceContract {
    AccountEssentialAuthResponse registerAccount(AccountRegisterRequest request);
    Account loginAccount(AccountLoginRequest login);
    Account checkAndGetAccount(String accountId);

    AccountRoleWritingResponse accountAddRole(RoleWritingRequest request)  throws JwtTokenException;
    Account accountAddRole(Account account, RoleNameEnum role);

    AccountRoleWritingResponse accountRemoveRole(RoleWritingRequest request) throws JwtTokenException;
    Account accountRemoveRole(Account account, RoleNameEnum role);
}
