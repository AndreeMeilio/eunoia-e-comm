package com.andreemeilioc.eunoia_e_comm.accounts.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountAddressWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountAddressServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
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
    public ResponseEntity<GenericRestApiResponse<AccountAddressBasicResponse>> getDetailAddress(@PathVariable(name = "accountAddressId") String id){
        return ResponseUtils.<AccountAddressBasicResponse>okGenericResponse(
                accountAddressServiceContract.getDetailAccountAddress(id),
                "The address request has been successfully"
        );
    }

    @GetMapping
    public ResponseEntity<GenericPageRestApiResponse<List<AccountAddressBasicResponse>>> getUserAccountAddresses(
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", required = false, defaultValue = "country") String sortBy,
            @RequestParam(name = "sortOrder", required = false, defaultValue = "asc") String sortOrder,
            @RequestParam(name = "s", required = false) String searchKey
    ) throws JwtTokenException {
        return ResponseUtils.<AccountAddressBasicResponse>pageResponse(
                accountAddressServiceContract.getAllAccountAddress(page, size, sortBy, sortOrder, searchKey),
                "The request for addresses has been successfully",
                page,
                size,
                sortBy,
                sortOrder
        );
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<AccountAddressWritingResponse>> createAddress(@Valid @RequestBody AccountAddressWritingRequest request) throws JwtTokenException {
        return ResponseUtils.<AccountAddressWritingResponse>createdGenericResponse(
                accountAddressServiceContract.createAccountAddress(request),
                "The address creation has been successfully"
        );
    }

    @PutMapping("/{accountAddressId}")
    public ResponseEntity<GenericRestApiResponse<AccountAddressWritingResponse>> updateAddress(@Valid @RequestBody AccountAddressWritingRequest request, @PathVariable(name = "accountAddressId") String id){
        return ResponseUtils.<AccountAddressWritingResponse>okGenericResponse(
                accountAddressServiceContract.updateAccountAddress(request, id),
                "The address update has been successfully"
        );
    }

    @DeleteMapping("/{accountAddressId}")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteAccountAddress(@PathVariable(name = "accountAddressId") String id){
        return ResponseUtils.<Boolean>okGenericResponse(
                accountAddressServiceContract.deleteAccountAddress(id),
                "The address deletion has been successfully"
        );
    }

    @PutMapping("/default/{accountAddressId}")
    public ResponseEntity<GenericRestApiResponse<AccountAddressBasicResponse>> updateDefaultAccountAddress(
            @PathVariable(name = "accountAddressId") String accountAddressId
    ) throws JwtTokenException{
        return ResponseUtils.<AccountAddressBasicResponse>okGenericResponse(
                accountAddressServiceContract.updateDefaultAccountAddress(accountAddressId),
                "The address default changing has been successfully"
        );
    }
}
