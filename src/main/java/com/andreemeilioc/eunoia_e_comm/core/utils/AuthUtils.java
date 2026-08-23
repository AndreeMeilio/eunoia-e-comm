package com.andreemeilioc.eunoia_e_comm.core.utils;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
import com.andreemeilioc.eunoia_e_comm.accounts.services.implement.AccountUserDetailsService;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class AuthUtils {

    @Autowired
    @Qualifier("accountUserDetailsService")
    private AccountUserDetailsService accountUserDetailsService;

    public Account getActiveAccount() throws JwtTokenException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) throw new JwtTokenException("Authentication is not valid, please re-login");

        return (Account) accountUserDetailsService.loadUserByUsername(Objects.requireNonNull(authentication.getPrincipal()).toString());
    }

    public String getActiveAccountId() throws JwtTokenException {
        return getActiveAccount().getId();
    }

    public String getActiveAccountUsername() throws JwtTokenException{
        return getActiveAccount().getUsername();
    }
}
