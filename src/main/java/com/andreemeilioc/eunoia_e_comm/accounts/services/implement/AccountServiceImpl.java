package com.andreemeilioc.eunoia_e_comm.accounts.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.mappers.AccountMapper;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountRegisterRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AccountServiceImpl implements AccountServiceContract {

    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private AccountMapper accountMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public AccountBasicResponse registerAccount(AccountRegisterRequest request) {
        return accountMapper.accountEntityToBasicResponse(
                accountRepository.save(new Account(
                        request.getUsername(),
                        passwordEncoder.encode(request.getPassword())
                ))
        );
    }
}
