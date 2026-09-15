package com.andreemeilioc.eunoia_e_comm.core.configs.security;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.TokenBlacklistedServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
import com.andreemeilioc.eunoia_e_comm.core.utils.JwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.token.Token;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtValidationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private TokenBlacklistedServiceContract tokenBlacklistedServiceContract;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = jwtUtils.getTokenFromCookies(request);

        if (token != null){
            System.out.println(token);
            try {
                Account account = jwtUtils.validateAndGetAccountForAuth(token);
                if (tokenBlacklistedServiceContract.checkForTokenBlacklisted(account.getId(), token))
                    throw new JwtTokenException("Token Invalid");

                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = UsernamePasswordAuthenticationToken.authenticated(account.getUsername(), null, account.getAccountRoles());
                usernamePasswordAuthenticationToken.setDetails(account.getId());

                System.out.println(usernamePasswordAuthenticationToken);
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
            } catch (JwtTokenException exception){
                System.out.println(exception.getMessage());
                throw exception;
            }
        }

        filterChain.doFilter(request, response);
    }
}
