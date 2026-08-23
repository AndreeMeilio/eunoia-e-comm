package com.andreemeilioc.eunoia_e_comm.core.configs.exceptions;

import org.springframework.security.core.AuthenticationException;

public class JwtTokenException extends AuthenticationException {
    public JwtTokenException(String message) {
        super(message);
    }
}
