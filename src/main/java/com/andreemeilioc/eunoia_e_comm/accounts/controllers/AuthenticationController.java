package com.andreemeilioc.eunoia_e_comm.accounts.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.mappers.AccountMapper;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountForgotPasswordRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountLoginRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountRegisterRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountEssentialAuthResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.enums.RoleNameEnum;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.enums.RestApiStatusEnum;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.JwtUtils;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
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

    @GetMapping("/verify")
    public ResponseEntity<GenericRestApiResponse<Boolean>> verifyAccountEmailVerification(
            @RequestParam(name = "code") String code
    ){
        return ResponseUtils.okGenericResponse(
                accountServiceContract.verifyAccountVerification(code),
                "The account verification email has been successfully"
        );
    }

    @PostMapping("/register")
    public ResponseEntity<GenericRestApiResponse<AccountBasicResponse>> registerAccount(
            @Valid @RequestBody AccountRegisterRequest request
    ){
        return ResponseUtils.createdGenericResponse(
                accountServiceContract.registerAccount(request, RoleNameEnum.ROLE_CUSTOMER),
                "The account registration has been successfully"
        );
    }

    @PostMapping("/login")
    public ResponseEntity<GenericRestApiResponse<AccountEssentialAuthResponse>> login(
            @Valid @RequestBody AccountLoginRequest request
    ){
        final Account account = accountServiceContract.loginAccount(request);

        String generateTokenJwt = jwtUtils.generateTokenForAuth(
                account.getId(),
                account.getUsername(),
                account.getAccountRoles()
        );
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

    @PostMapping("/send-verification")
    public ResponseEntity<GenericRestApiResponse<Boolean>> sendVerificationCode(
            @RequestParam(name = "email") String email
    ){
        return ResponseUtils.okGenericResponse(
                accountServiceContract.sendVerificationAccountLink(email, null),
                "The account validation email has been sent"
        );
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<GenericRestApiResponse<Boolean>> sendEmailForgotPassword(
            @RequestParam(name = "email") String email
    ){
        return ResponseUtils.okGenericResponse(
                accountServiceContract.sendEmailForgotPassword(email),
                "The forgot password form email has been sent"
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<Boolean> logoutAuth(){
        final ResponseCookie cookie = ResponseCookie
                .from("token", null)
                .path("/api")
                .secure(true)
                .httpOnly(true)
                .maxAge(0)
                .build();

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(true);
    }

    @PutMapping("/forgot-password/submit")
    public ResponseEntity<GenericRestApiResponse<Boolean>> updateNewPasswordFromForgotPassword(
            @RequestParam(name = "code") String code,
            @Valid @RequestBody AccountForgotPasswordRequest request
    ){
        return ResponseUtils.okGenericResponse(
                accountServiceContract.updatePasswordFromForgotPassword(code, request),
                "The account password has been updated"
        );
    }
}
