package com.andreemeilioc.eunoia_e_comm.accounts.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountRegisterRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.enums.RestApiStatusEnum;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    @Autowired
    private AccountServiceContract accountServiceContract;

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
}
