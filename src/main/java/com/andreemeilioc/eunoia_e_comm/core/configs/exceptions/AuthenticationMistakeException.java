package com.andreemeilioc.eunoia_e_comm.core.configs.exceptions;

public class AuthenticationMistakeException extends RuntimeException {
    public AuthenticationMistakeException(String message) {
        super(message);
    }
}
