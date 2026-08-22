package com.andreemeilioc.eunoia_e_comm.accounts.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.RoleWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountRoleWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.RoleBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.RoleServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.enums.RestApiStatusEnum;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import jakarta.validation.Valid;
import org.hibernate.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.awt.print.Pageable;
import java.util.List;

@RestController
@RequestMapping("/api/accounts/role")
public class RoleController {

    @Autowired
    private RoleServiceContract roleServiceContract;
    @Autowired
    private AccountServiceContract accountServiceContract;

    @GetMapping
    public ResponseEntity<GenericPageRestApiResponse<List<RoleBasicResponse>>> getAllRoles(
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", required = false, defaultValue = "roleName") String sortBy,
            @RequestParam(name = "sortOrder", required = false, defaultValue = "asc") String sortOrder
    ){
        Page<RoleBasicResponse> roles = roleServiceContract.getAllRoles(page, size, sortBy, sortOrder);

        final GenericPageRestApiResponse<List<RoleBasicResponse>> response = new GenericPageRestApiResponse<>(
                RestApiStatusEnum.success,
                "The request for roles has been successfully",
                roles.getContent(),
                roles.getTotalElements(),
                roles.getTotalPages(),
                page,
                size,
                sortBy,
                sortOrder
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{roleId}")
    public ResponseEntity<GenericRestApiResponse<RoleBasicResponse>> getSpesificRole(@PathVariable(name = "roleId") String roleId){
        final GenericRestApiResponse<RoleBasicResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "Get spesific role has been successfully",
                roleServiceContract.getSpesificRole(roleId)
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<RoleBasicResponse>> createRole(@Valid @RequestBody RoleWritingRequest request){
        final GenericRestApiResponse<RoleBasicResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The role creation has been successfully",
                roleServiceContract.createRole(request)
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{roleId}")
    public ResponseEntity<GenericRestApiResponse<RoleBasicResponse>> updateRole(@Valid @RequestBody RoleWritingRequest request, @PathVariable(name = "roleId") String roleId){
        final GenericRestApiResponse<RoleBasicResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The role update has been successfully",
                roleServiceContract.updateRole(request, roleId)
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{roleId}")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteRole(@PathVariable(name = "roleId") String roleId){
        final GenericRestApiResponse<Boolean> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The role update has been successfully",
                roleServiceContract.deleteRole(roleId)
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/add/{accountId}")
    public ResponseEntity<GenericRestApiResponse<AccountRoleWritingResponse>> addAccountRole(@Valid @RequestBody RoleWritingRequest request, @PathVariable(name = "accountId") String accountId){
        final GenericRestApiResponse<AccountRoleWritingResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The role update has been successfully",
                accountServiceContract.accountAddRole(request, accountId)
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @DeleteMapping("/remove/{accountId}")
    public ResponseEntity<GenericRestApiResponse<AccountRoleWritingResponse>> removeAccountRole(@Valid @RequestBody RoleWritingRequest request, @PathVariable(name = "accountId") String accountId){
        final GenericRestApiResponse<AccountRoleWritingResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The role update has been successfully",
                accountServiceContract.accountRemoveRole(request, accountId)
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
