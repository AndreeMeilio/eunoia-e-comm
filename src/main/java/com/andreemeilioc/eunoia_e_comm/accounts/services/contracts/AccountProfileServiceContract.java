package com.andreemeilioc.eunoia_e_comm.accounts.services.contracts;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountProfileWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.AccountProfile;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;

public interface AccountProfileServiceContract {
    AccountProfileWritingResponse createAccountProfile(AccountProfileWritingRequest accountProfileRequest) throws JwtTokenException;

    AccountProfileBasicResponse getDetailAccountProfile() throws JwtTokenException;

    AccountProfileWritingResponse updateAccountProfile(AccountProfileWritingRequest accountProfileRequest) throws JwtTokenException;

    Boolean clearAccountProfile() throws JwtTokenException;

    AccountProfile checkAndGetAccountProfileExistence(Account account);

    Boolean changeEmailAccountProfile(String newEmail);
}