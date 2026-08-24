package com.andreemeilioc.eunoia_e_comm.accounts.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountProfileWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountProfileServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts/profile")
public class AccountProfileController {

    @Autowired
    private AccountProfileServiceContract accountProfileServiceContract;

    @GetMapping
    public ResponseEntity<GenericRestApiResponse<AccountProfileBasicResponse>> getDetailAccountProfile() throws JwtTokenException {
        return ResponseUtils.<AccountProfileBasicResponse>okGenericResponse(
                accountProfileServiceContract.getDetailAccountProfile(),
                "The account profile reading has been successfully"
        );
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<AccountProfileWritingResponse>> createAccountProfile(@Valid @RequestBody AccountProfileWritingRequest accountProfileWritingRequest) throws JwtTokenException{
        return ResponseUtils.<AccountProfileWritingResponse>createdGenericResponse(
                accountProfileServiceContract.createAccountProfile(accountProfileWritingRequest),
                "The account profile creation has been successfully"
        );
    }

    @PutMapping
    public ResponseEntity<GenericRestApiResponse<AccountProfileWritingResponse>> updateAccountProfile(@Valid @RequestBody AccountProfileWritingRequest accountProfileWritingRequest) throws JwtTokenException{
        return ResponseUtils.<AccountProfileWritingResponse>okGenericResponse(
                accountProfileServiceContract.updateAccountProfile(accountProfileWritingRequest),
                "The account profile update has been successfully"
        );
    }

    @DeleteMapping
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteAccountProfile() throws JwtTokenException{
        return ResponseUtils.<Boolean>okGenericResponse(
                accountProfileServiceContract.deleteAccountProfile(),
                "The account profile deletion has been successfully"
        );
    }
}
