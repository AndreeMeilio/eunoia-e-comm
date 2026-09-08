package com.andreemeilioc.eunoia_e_comm.accounts.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountChangePasswordRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.NonActiveAccountWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.NonActiveAccountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.requests.PageParam;
import com.andreemeilioc.eunoia_e_comm.core.requests.PageParamRequest;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts/")
public class NonActiveAccountController {

    @Autowired
    private AccountServiceContract accountServiceContract;

    @GetMapping("/nonActive/logs")
    public ResponseEntity<GenericPageRestApiResponse<List<NonActiveAccountBasicResponse>>> getAllNonActiveLogs(
            @PageParam(defaultSortBy = "nonActiveTime", defaultSortOrder = "desc") PageParamRequest param,
            @RequestParam(name = "accountId", required = false) String accountId,
            @RequestParam(name = "actionById", required = false) String actionById,
            @RequestParam(name = "action", required = false) String action
    ){
        return ResponseUtils.pageResponse(
                accountServiceContract.getAllNonActiveAccountLog(
                        param.getPage(),
                        param.getSize(),
                        param.getSortBy(),
                        param.getSortOrder(),
                        accountId,
                        actionById,
                        action
                ),
                "The non active logs request has been successfully"
        );
    }

    @PutMapping("/{accountId}/blacklist")
    public ResponseEntity<GenericRestApiResponse<NonActiveAccountBasicResponse>> blacklistAccount(
            @PathVariable(name = "accountId") String accountId,
            @Valid @RequestBody NonActiveAccountWritingRequest request
    ){
        return ResponseUtils.okGenericResponse(
                accountServiceContract.blacklistAccount(accountId, request),
                "The account blacklist has been successfully"
        );
    }

    @PutMapping("/{accountId}/unblacklist")
    public ResponseEntity<GenericRestApiResponse<NonActiveAccountBasicResponse>> openBlacklistAccount(
            @PathVariable(name = "accountId") String accountId,
            @Valid @RequestBody NonActiveAccountWritingRequest request
    ){
        return ResponseUtils.okGenericResponse(
                accountServiceContract.openBlacklistAccount(accountId, request),
                "The account open blacklist has been successfully"
        );
    }

    @PutMapping("/disable")
    public ResponseEntity<GenericRestApiResponse<NonActiveAccountBasicResponse>> disableAccount(
            @Valid @RequestBody NonActiveAccountWritingRequest request
    ){
        return ResponseUtils.okGenericResponse(
                accountServiceContract.deactivateAccount(request),
                "The account deactivate has been successfully"
        );
    }

    @PutMapping("/activate")
    public ResponseEntity<GenericRestApiResponse<NonActiveAccountBasicResponse>> activateAccount(
            @Valid @RequestBody NonActiveAccountWritingRequest request
    ){
        return ResponseUtils.okGenericResponse(
                accountServiceContract.activateAccount(request),
                "The account activate has been successfully"
        );
    }

    @PutMapping("/change-password")
    public ResponseEntity<GenericRestApiResponse<Boolean>> changePassword(
            @Valid @RequestBody AccountChangePasswordRequest request
    ){
        return ResponseUtils.okGenericResponse(
                accountServiceContract.changePassword(request),
                "The password changing has been successfully"
        );
    }
}
