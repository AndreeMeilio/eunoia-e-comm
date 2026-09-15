package com.andreemeilioc.eunoia_e_comm.accounts.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountProfileWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountProfileServiceContract;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.TokenBlacklistedServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
import com.andreemeilioc.eunoia_e_comm.core.enums.RestApiStatusEnum;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.JwtUtils;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts/profile")
public class AccountProfileController {

    @Autowired
    private AccountProfileServiceContract accountProfileServiceContract;
    @Autowired
    private TokenBlacklistedServiceContract tokenBlacklistedServiceContract;
    @Autowired
    private JwtUtils jwtUtils;

    @GetMapping
    public ResponseEntity<GenericRestApiResponse<AccountProfileBasicResponse>> getDetailAccountProfile() throws JwtTokenException {
        return ResponseUtils.okGenericResponse(
                accountProfileServiceContract.getDetailAccountProfile(),
                "The account profile reading has been successfully"
        );
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<AccountProfileWritingResponse>> createAccountProfile(
            @Valid @RequestBody AccountProfileWritingRequest accountProfileWritingRequest
    ) throws JwtTokenException{
        return ResponseUtils.createdGenericResponse(
                accountProfileServiceContract.createAccountProfile(accountProfileWritingRequest),
                "The account profile creation has been successfully"
        );
    }

    @PutMapping
    public ResponseEntity<GenericRestApiResponse<AccountProfileWritingResponse>> updateAccountProfile(
            @Valid @RequestBody AccountProfileWritingRequest accountProfileWritingRequest
    ) throws JwtTokenException{
        return ResponseUtils.okGenericResponse(
                accountProfileServiceContract.updateAccountProfile(accountProfileWritingRequest),
                "The account profile update has been successfully"
        );
    }

    @PutMapping("/change-email")
    public ResponseEntity<GenericRestApiResponse<Boolean>> changeEmailAccountProfile(
            @RequestParam(name = "email") String email,
            HttpServletRequest request
    ) {
        tokenBlacklistedServiceContract.addTokenIntoBlacklisted(jwtUtils.getTokenFromCookies(request));
        final ResponseCookie cookie = ResponseCookie
                .from("token", null)
                .path("/api")
                .secure(true)
                .httpOnly(true)
                .maxAge(0)
                .build();

        final GenericRestApiResponse<Boolean> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The account profile email has been change, please check your new email to verify email so you can login again",
                accountProfileServiceContract.changeEmailAccountProfile(email)
        );

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(response);
    }

    @DeleteMapping("/clear")
    public ResponseEntity<GenericRestApiResponse<Boolean>> clearAccountProfile() throws JwtTokenException{
        return ResponseUtils.okGenericResponse(
                accountProfileServiceContract.clearAccountProfile(),
                "The account profile clearing has been successfully"
        );
    }
}
