package com.andreemeilioc.eunoia_e_comm.accounts.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountProfileWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountProfileServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
import com.andreemeilioc.eunoia_e_comm.core.enums.RestApiStatusEnum;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts/profile")
public class AccountProfileController {

    @Autowired
    private AccountProfileServiceContract accountProfileServiceContract;

    @GetMapping
    public ResponseEntity<GenericRestApiResponse<AccountProfileBasicResponse>> getDetailAccountProfile() throws JwtTokenException {
        final GenericRestApiResponse<AccountProfileBasicResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "the account profile reading has been successfully",
                accountProfileServiceContract.getDetailAccountProfile()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<AccountProfileWritingResponse>> createAccountProfile(@Valid @RequestBody AccountProfileWritingRequest accountProfileWritingRequest) throws JwtTokenException{
        final GenericRestApiResponse<AccountProfileWritingResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The account profile writing has been successfully",
                accountProfileServiceContract.createAccountProfile(accountProfileWritingRequest)
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping
    public ResponseEntity<GenericRestApiResponse<AccountProfileWritingResponse>> updateAccountProfile(@Valid @RequestBody AccountProfileWritingRequest accountProfileWritingRequest) throws JwtTokenException{
        final GenericRestApiResponse<AccountProfileWritingResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The account profile writing has been successfully",
                accountProfileServiceContract.updateAccountProfile(accountProfileWritingRequest)
        );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping
    public ResponseEntity<GenericRestApiResponse<?>> deleteAccountProfile() throws JwtTokenException{
        final GenericRestApiResponse<?> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The account profile writing has been successfully",
                accountProfileServiceContract.deleteAccountProfile()
        );

        return ResponseEntity.ok(response);
    }
}
