package com.andreemeilioc.eunoia_e_comm.core.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class CookieUtils {
    @Value("${spring.app.client.cookie.path}")
    private String cookiePath;
    @Value("${spring.app.client.cookie.secure}")
    private boolean isSecure;
    @Value("${spring.app.client.cookie.httpOnly}")
    private boolean isHttpOnly;
    @Value("${spring.app.client.cookie.maxAge}")
    private Long maxAge;

    public ResponseCookie generateCookie(String key, String value){
        return ResponseCookie
                .from(key, value)
                .path(cookiePath)
                .secure(isSecure)
                .httpOnly(isHttpOnly)
                .maxAge(maxAge)
                .build();
    }

    public ResponseCookie clearCookie(String key){
        return ResponseCookie
                .from(key, null)
                .path(cookiePath)
                .secure(isSecure)
                .httpOnly(isHttpOnly)
                .maxAge(0)
                .build();
    }
}
