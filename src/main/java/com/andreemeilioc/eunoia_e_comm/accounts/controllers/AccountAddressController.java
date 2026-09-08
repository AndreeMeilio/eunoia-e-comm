package com.andreemeilioc.eunoia_e_comm.accounts.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountAddressWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountAddressServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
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
@RequestMapping("/api/accounts/address")
public class AccountAddressController {

    @Autowired
    private AccountAddressServiceContract accountAddressServiceContract;

    @GetMapping("/detail/{accountAddressId}")
    public ResponseEntity<GenericRestApiResponse<AccountAddressBasicResponse>> getDetailAddress(
            @PathVariable(name = "accountAddressId") String id
    ){
        return ResponseUtils.okGenericResponse(
                accountAddressServiceContract.getDetailAccountAddress(id),
                "The address request has been successfully"
        );
    }

    @GetMapping
    public ResponseEntity<GenericPageRestApiResponse<List<AccountAddressBasicResponse>>> getUserAccountAddresses(
            @PageParam(defaultSortBy = "country") PageParamRequest param
    ) throws JwtTokenException {
        return ResponseUtils.pageResponse(
                accountAddressServiceContract.getAllAccountAddress(
                        param.getPage(),
                        param.getSize(),
                        param.getSortBy(),
                        param.getSortOrder(),
                        param.getSearch()
                ),
                "The request for addresses has been successfully"
        );
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<AccountAddressWritingResponse>> createAddress(
            @Valid @RequestBody AccountAddressWritingRequest request
    ) throws JwtTokenException {
        return ResponseUtils.createdGenericResponse(
                accountAddressServiceContract.createAccountAddress(request),
                "The address creation has been successfully"
        );
    }

    @PutMapping("/{accountAddressId}")
    public ResponseEntity<GenericRestApiResponse<AccountAddressWritingResponse>> updateAddress(
            @Valid @RequestBody AccountAddressWritingRequest request,
            @PathVariable(name = "accountAddressId") String id
    ){
        return ResponseUtils.okGenericResponse(
                accountAddressServiceContract.updateAccountAddress(request, id),
                "The address update has been successfully"
        );
    }

    @PutMapping("/default/{accountAddressId}")
    public ResponseEntity<GenericRestApiResponse<AccountAddressBasicResponse>> updateDefaultAccountAddress(
            @PathVariable(name = "accountAddressId") String accountAddressId
    ) throws JwtTokenException{
        return ResponseUtils.okGenericResponse(
                accountAddressServiceContract.updateDefaultAccountAddress(accountAddressId),
                "The address default changing has been successfully"
        );
    }

    @DeleteMapping("/{accountAddressId}")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteAccountAddress(
            @PathVariable(name = "accountAddressId") String id
    ){
        return ResponseUtils.okGenericResponse(
                accountAddressServiceContract.deleteAccountAddress(id),
                "The address deletion has been successfully"
        );
    }
}
