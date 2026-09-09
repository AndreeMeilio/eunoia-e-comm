package com.andreemeilioc.eunoia_e_comm.accounts.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.TokenBlacklisted;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.TokenBlacklistedRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.TokenBlacklistedServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.core.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.ZoneId;

@Service
public class TokenBlacklistedServiceImpl implements TokenBlacklistedServiceContract {

    @Autowired
    private TokenBlacklistedRepository tokenBlacklistedRepository;
    @Autowired
    private AuthUtils authUtils;
    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public void addTokenIntoBlacklisted(String token) {
        final Account account = authUtils.getActiveAccount();
        final Claims claim = jwtUtils.validateAndGetData(token);
        final TokenBlacklisted tokenBlacklisted = new TokenBlacklisted(
                null,
                token,
                claim.getExpiration().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime(),
                account
        );

        tokenBlacklistedRepository.save(tokenBlacklisted);
    }

    @Override
    public boolean checkForTokenBlacklisted(String accountId, String token) {
        tokenBlacklistedRepository.deleteAllExpiredTokenBlackListedByAccount(accountId);

        return tokenBlacklistedRepository.existsByToken(token);
    }
}
