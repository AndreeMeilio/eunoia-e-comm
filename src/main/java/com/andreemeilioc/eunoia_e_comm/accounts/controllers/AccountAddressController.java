package com.andreemeilioc.eunoia_e_comm.accounts.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountAddressWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.RoleBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountAddressServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.enums.RestApiStatusEnum;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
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
        final GenericRestApiResponse<AccountAddressBasicResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The address request has been successfully",
                accountAddressServiceContract.getDetailAccountAddress(id)
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<GenericPageRestApiResponse<List<AccountAddressBasicResponse>>> getAllRoles(
            @PathVariable(name = "accountId") String accountId,
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", required = false, defaultValue = "country") String sortBy,
            @RequestParam(name = "sortOrder", required = false, defaultValue = "asc") String sortOrder
    ){
        Page<AccountAddressBasicResponse> addresses = accountAddressServiceContract.getAllAccountAddress(accountId, page, size, sortBy, sortOrder);

        final GenericPageRestApiResponse<List<AccountAddressBasicResponse>> response = new GenericPageRestApiResponse<>(
                RestApiStatusEnum.success,
                "The request for addresses has been successfully",
                addresses.getContent(),
                addresses.getTotalElements(),
                addresses.getTotalPages(),
                page,
                size,
                sortBy,
                sortOrder
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{accountId}")
    public ResponseEntity<GenericRestApiResponse<AccountAddressWritingResponse>> createAddress(@Valid @RequestBody AccountAddressWritingRequest request, @PathVariable(name = "accountId") String accountId){
        final GenericRestApiResponse<AccountAddressWritingResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The address creation has been successfully",
                accountAddressServiceContract.createAccountAddress(request, accountId)
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{accountAddressId}")
    public ResponseEntity<GenericRestApiResponse<AccountAddressWritingResponse>> updateAddress(@Valid @RequestBody AccountAddressWritingRequest request, @PathVariable(name = "accountAddressId") String id){
        final GenericRestApiResponse<AccountAddressWritingResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The address update has been successfully",
                accountAddressServiceContract.updateAccountAddress(request, id)
        );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{accountAddressId}")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteAccountAddress(@PathVariable(name = "accountAddressId") String id){
        final GenericRestApiResponse<Boolean> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The address deletion has been successfully",
                accountAddressServiceContract.deleteAccountAddress(id)
        );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{accountId}/{accountAddressId}")
    public ResponseEntity<GenericRestApiResponse<AccountAddressBasicResponse>> updateDefaultAccountAddress(
            @PathVariable(name = "accountId") String accountId,
            @PathVariable(name = "accountAddressId") String accountAddressId
    ){
        final GenericRestApiResponse<AccountAddressBasicResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The address default changing has been successfully",
                accountAddressServiceContract.updateDefaultAccountAddress(accountId, accountAddressId)
        );

        return ResponseEntity.ok(response);
    }
}
