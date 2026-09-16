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
import com.andreemeilioc.eunoia_e_comm.core.utils.CookieUtils;
import com.andreemeilioc.eunoia_e_comm.core.utils.JwtUtils;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AccountServiceContract accountServiceContract;
    private final AccountMapper accountMapper;
    private final JwtUtils jwtUtils;
    private final CookieUtils cookieUtils;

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
        final String generateTokenJwt = jwtUtils.generateTokenForAuth(
                account.getId(),
                account.getUsername(),
                account.getAccountRoles()
        );
        final GenericRestApiResponse<AccountEssentialAuthResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The account has logged in successfuly",
                accountMapper.accountEntityToEssentialAuthResponse(account)
        );

        return ResponseEntity.ok().header(
                HttpHeaders.SET_COOKIE,
                cookieUtils.generateCookie("token", generateTokenJwt).toString()
        ).body(response);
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
