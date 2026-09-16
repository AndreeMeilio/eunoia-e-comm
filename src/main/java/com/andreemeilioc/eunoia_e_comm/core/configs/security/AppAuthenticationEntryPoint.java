package com.andreemeilioc.eunoia_e_comm.core.configs.security;

import com.andreemeilioc.eunoia_e_comm.core.enums.RestApiStatusEnum;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.CookieUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

public class AppAuthenticationEntryPoint implements AuthenticationEntryPoint {
    @Autowired
    private CookieUtils cookieUtils;
    
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        final GenericRestApiResponse<String> responseData = new GenericRestApiResponse<>(
                RestApiStatusEnum.fail,
                "The api request has failed",
                authException.getMessage()
        );

        response.setHeader(HttpHeaders.SET_COOKIE, cookieUtils.clearCookie("token").toString());
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(new ObjectMapper().writeValueAsString(responseData));
    }
}
