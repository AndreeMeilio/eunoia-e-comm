package com.andreemeilioc.eunoia_e_comm.accounts.services.contracts;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.*;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountEssentialAuthResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountRoleWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.NonActiveAccountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.RoleNameEnum;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
import org.springframework.data.domain.Page;

public interface AccountServiceContract {
    AccountEssentialAuthResponse registerAccount(AccountRegisterRequest request);
    Account loginAccount(AccountLoginRequest login);
    Account checkAndGetAccount(String accountId);
    Boolean sendVerificationAccountLink(String email, Account account);
    Boolean verifyAccountVerification(String code);

    AccountRoleWritingResponse accountAddRole(String accountId, RoleWritingRequest request)  throws JwtTokenException;
    Account accountAddRole(Account account, RoleNameEnum role);

    AccountRoleWritingResponse accountRemoveRole(String accountId, RoleWritingRequest request) throws JwtTokenException;
    Account accountRemoveRole(Account account, RoleNameEnum role);

    NonActiveAccountBasicResponse blacklistAccount(String accountId, NonActiveAccountWritingRequest request);
    NonActiveAccountBasicResponse openBlacklistAccount(String accountId, NonActiveAccountWritingRequest request);
    NonActiveAccountBasicResponse deactivateAccount(NonActiveAccountWritingRequest request);
    NonActiveAccountBasicResponse activateAccount(NonActiveAccountWritingRequest request);
    Page<NonActiveAccountBasicResponse> getAllNonActiveAccountLog(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder,
            String accountId,
            String actionById,
            String actionType
    );

    Boolean changePassword(AccountChangePasswordRequest request);
    Boolean sendEmailForgotPassword(String email);
    Boolean updatePasswordFromForgotPassword(String code, AccountForgotPasswordRequest request);
}
