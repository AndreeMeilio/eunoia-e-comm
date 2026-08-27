package com.andreemeilioc.eunoia_e_comm.accounts.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountChangePasswordRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.NonActiveAccountWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.NonActiveBlacklistAccountWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.NonActiveAccountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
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
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", required = false, defaultValue = "nonActiveTime") String sortBy,
            @RequestParam(name = "sortOrder", required = false, defaultValue = "desc") String sortOrder,
            @RequestParam(name = "accountId", required = false) String accountId,
            @RequestParam(name = "actionById", required = false) String actionById,
            @RequestParam(name = "action", required = false) String action
    ){
        return ResponseUtils.pageResponse(
                accountServiceContract.getAllNonActiveAccountLog(
                        page, size, sortBy, sortOrder, accountId, actionById, action
                ),
                "The non active logs request has been successfully",
                page,
                size,
                sortBy,
                sortOrder
        );
    }

    @PutMapping("/blacklist")
    public ResponseEntity<GenericRestApiResponse<NonActiveAccountBasicResponse>> blacklistAccount(@Valid @RequestBody NonActiveBlacklistAccountWritingRequest request){
        return ResponseUtils.<NonActiveAccountBasicResponse>okGenericResponse(
                accountServiceContract.blacklistAccount(request),
                "The account blacklist has been successfully"
        );
    }

    @PutMapping("/unblacklist")
    public ResponseEntity<GenericRestApiResponse<NonActiveAccountBasicResponse>> openBlacklistAccount(@Valid @RequestBody NonActiveBlacklistAccountWritingRequest request){
        return ResponseUtils.<NonActiveAccountBasicResponse>okGenericResponse(
                accountServiceContract.openBlacklistAccount(request),
                "The account open blacklist has been successfully"
        );
    }

    @PutMapping("/disable")
    public ResponseEntity<GenericRestApiResponse<NonActiveAccountBasicResponse>> disableAccount(@Valid @RequestBody NonActiveAccountWritingRequest request){
        return ResponseUtils.<NonActiveAccountBasicResponse>okGenericResponse(
                accountServiceContract.deactivateAccount(request),
                "The account deactivate has been successfully"
        );
    }

    @PutMapping("/activate")
    public ResponseEntity<GenericRestApiResponse<NonActiveAccountBasicResponse>> activateAccount(@Valid @RequestBody NonActiveAccountWritingRequest request){
        return ResponseUtils.<NonActiveAccountBasicResponse>okGenericResponse(
                accountServiceContract.activateAccount(request),
                "The account activate has been successfully"
        );
    }

    @PutMapping("/change-password")
    public ResponseEntity<GenericRestApiResponse<Boolean>> changePassword(@Valid @RequestBody AccountChangePasswordRequest request){
        return ResponseUtils.<Boolean>okGenericResponse(
                accountServiceContract.changePassword(request),
                "The password changing has been successfully"
        );
    }
}
