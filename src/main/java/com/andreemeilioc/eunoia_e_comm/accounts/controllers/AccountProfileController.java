package com.andreemeilioc.eunoia_e_comm.accounts.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountProfileWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileBasicReadingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountProfileServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.enums.RestApiStatusEnum;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account/profile")
public class AccountProfileController {

    @Autowired
    private AccountProfileServiceContract accountProfileServiceContract;

    @GetMapping("/{accountId}")
    public ResponseEntity<GenericRestApiResponse<AccountProfileBasicReadingResponse>> getDetailAccountProfile(@PathVariable(name = "accountId") String accountId){
        final GenericRestApiResponse<AccountProfileBasicReadingResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "the account profile reading has been successfully",
                accountProfileServiceContract.getDetailAccountProfile(accountId)
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{accountId}")
    public ResponseEntity<GenericRestApiResponse<AccountProfileWritingResponse>> createAccountProfile(@Valid @RequestBody AccountProfileWritingRequest accountProfileWritingRequest, @PathVariable(name = "accountId") String accountId){
        final GenericRestApiResponse<AccountProfileWritingResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The account profile writing has been successfully",
                accountProfileServiceContract.createAccountProfile(accountProfileWritingRequest, accountId)
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{accountId}")
    public ResponseEntity<GenericRestApiResponse<AccountProfileWritingResponse>> updateAccountProfile(@Valid @RequestBody AccountProfileWritingRequest accountProfileWritingRequest, @PathVariable(name = "accountId") String accountId){
        final GenericRestApiResponse<AccountProfileWritingResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The account profile writing has been successfully",
                accountProfileServiceContract.updateAccountProfile(accountProfileWritingRequest, accountId)
        );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{accountId}")
    public ResponseEntity<GenericRestApiResponse<?>> deleteAccountProfile(@PathVariable(name = "accountId") String accountId){
        final GenericRestApiResponse<?> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The account profile writing has been successfully",
                accountProfileServiceContract.deleteAccountProfile(accountId)
        );

        return ResponseEntity.ok(response);
    }
}
