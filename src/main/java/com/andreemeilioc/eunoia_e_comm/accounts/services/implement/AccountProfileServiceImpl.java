package com.andreemeilioc.eunoia_e_comm.accounts.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.mappers.AccountProfileMapper;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountProfileWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.AccountProfile;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountProfileRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountProfileServiceContract;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.BussinessRequirementInvalidException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceUniqueException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.mailers.services.contract.EmailServiceContract;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AccountProfileServiceImpl implements AccountProfileServiceContract {

    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private AccountProfileRepository accountProfileRepository;
    @Autowired
    private AccountProfileMapper accountProfileMapper;
    @Autowired
    private EmailServiceContract emailServiceContract;
    @Autowired
    private AccountServiceContract accountServiceContract;

    @Autowired
    private AuthUtils authUtils;

    @Transactional
    @Override
    public AccountProfileWritingResponse createAccountProfile(AccountProfileWritingRequest accountProfileRequest) throws JwtTokenException {
        Account account = authUtils.getActiveAccount();

        if (account.getAccountProfile() != null) throw new ResourceUniqueException("Your account has already have profile account, use update profile instead");

        AccountProfile accountProfile = accountProfileMapper.accountProfileWritingDtoToEntity(accountProfileRequest);
        accountProfile.setAccount(account);
        accountProfile = accountProfileRepository.save(accountProfile);

        account.setAccountProfile(accountProfile);

        return accountProfileMapper.accountEntityToWritingResponseDto(accountProfile);
    }

    @Override
    public AccountProfileBasicResponse getDetailAccountProfile() throws JwtTokenException {
        final Account account = authUtils.getActiveAccount();

        checkAndGetAccountProfileExistence(account);

        return accountProfileMapper.accountEntityToBasicReadingResponse(
                account.getAccountProfile()
        );
    }

    @Transactional
    @Override
    public AccountProfileWritingResponse updateAccountProfile(AccountProfileWritingRequest accountProfileRequest) throws JwtTokenException{
        final Account account = authUtils.getActiveAccount();

        AccountProfile accountProfile = checkAndGetAccountProfileExistence(account);
        accountProfile.setFirstName(accountProfileRequest.getFirstName());
        accountProfile.setLastName(accountProfileRequest.getLastName());
        accountProfile.setAlias(accountProfileRequest.getAlias());
        accountProfile.setPhoneNumber(accountProfileRequest.getPhoneNumber());

        return accountProfileMapper.accountEntityToWritingResponseDto(accountProfile);
    }

    @Transactional
    @Override
    public Boolean clearAccountProfile() throws JwtTokenException {
        Account account = authUtils.getActiveAccount();
        AccountProfile accountProfile = checkAndGetAccountProfileExistence(account);

        accountProfile.setFirstName(null);
        accountProfile.setLastName(null);
        accountProfile.setAlias(null);
        accountProfile.setPhoneNumber(null);

        return true;
    }

    @Override
    public AccountProfile checkAndGetAccountProfileExistence(Account account){
        if (account.getAccountProfile() == null) throw new ResourceNotFoundException("Account with id " + account.getId() + " doesn't have account profile data");

        return account.getAccountProfile();
    }

    @Transactional
    @Override
    public Boolean changeEmailAccountProfile(String newEmail) {
        Account account = authUtils.getActiveAccount();
        AccountProfile accountProfile = account.getAccountProfile();

        if (accountProfile == null) throw new ResourceNotFoundException("Your account doesn't have account profile");
        if (accountProfile.getEmail().equals(newEmail)) throw new BussinessRequirementInvalidException("Your new email cannot be the same as old email");
        if (accountProfileRepository.existsByEmail(newEmail)) throw new ResourceUniqueException("Your new Email has already been used");

        accountProfile.setEmail(newEmail);
        account.setIsVerified(false);

        accountServiceContract.sendVerificationAccountLink(newEmail, account);

        return true;
    }
}
