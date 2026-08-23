package com.andreemeilioc.eunoia_e_comm.accounts.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.mappers.AccountMapper;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountLoginRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountRegisterRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountEssentialAuthResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.enums.RestApiStatusEnum;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.JwtUtils;
import jakarta.validation.Valid;
import org.apache.catalina.connector.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    @Autowired
    private AccountServiceContract accountServiceContract;

    @Autowired
    private AccountMapper accountMapper;
    @Autowired
    private JwtUtils jwtUtils;

    @Value("${spring.app.jwtExpirationTime}")
    private Long jwtExpirationTime;

    @PostMapping("/register")
    public ResponseEntity<GenericRestApiResponse<AccountBasicResponse>> registerAccount(
            @Valid @RequestBody AccountRegisterRequest request
    ){
        return new ResponseEntity<>(new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The account registration has been successfully",
                accountServiceContract.registerAccount(request)
        ), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<GenericRestApiResponse<AccountEssentialAuthResponse>> login(@Valid @RequestBody AccountLoginRequest request){
        final Account account = accountServiceContract.loginAccount(request);

        String generateTokenJwt = jwtUtils.generateToken(account.getUsername(), account.getAccountRoles());
        ResponseCookie responseCookie = ResponseCookie
                .from("token", generateTokenJwt)
                .path("/api")
                .secure(true)
                .httpOnly(true)
                .maxAge(jwtExpirationTime)
                .build();

        final GenericRestApiResponse<AccountEssentialAuthResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The account has logged in successfuly",
                accountMapper.accountEntityToEssentialAuthResponse(account)
        );

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, responseCookie.toString()).body(response);
    }
}
