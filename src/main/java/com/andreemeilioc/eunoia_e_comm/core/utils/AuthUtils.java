package com.andreemeilioc.eunoia_e_comm.core.utils;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.services.implement.AccountUserDetailsService;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Component
public class AuthUtils {

    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public Account getActiveAccount() throws JwtTokenException {
        return accountRepository.getReferenceById(getActiveAccountId());
    }

    public String getActiveAccountId(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) throw new JwtTokenException("Authentication is not valid, please re-login");

        return String.valueOf(authentication.getDetails() instanceof WebAuthenticationDetails ? "-" : authentication.getDetails());
    }

    public String generateCodeVerification(String username, String email){
        return passwordEncoder.encode(UUID.randomUUID().toString().concat(username).concat(email));
    }
}
