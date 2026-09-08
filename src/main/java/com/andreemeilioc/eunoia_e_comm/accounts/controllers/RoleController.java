package com.andreemeilioc.eunoia_e_comm.accounts.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.RoleWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountRoleWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.RoleBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.RoleServiceContract;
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
@RequestMapping("/api/accounts/role")
public class RoleController {

    @Autowired
    private RoleServiceContract roleServiceContract;
    @Autowired
    private AccountServiceContract accountServiceContract;

    @GetMapping
    public ResponseEntity<GenericPageRestApiResponse<List<RoleBasicResponse>>> getAllRoles(
            @PageParam(defaultSortBy = "roleName") PageParamRequest param
    ){
        return ResponseUtils.pageResponse(
                roleServiceContract.getAllRoles(
                        param.getPage(),
                        param.getSize(),
                        param.getSortBy(),
                        param.getSortOrder()
                ),
                "The request for roles has been successfully"
        );
    }

    @GetMapping("/{roleId}")
    public ResponseEntity<GenericRestApiResponse<RoleBasicResponse>> getSpesificRole(
            @PathVariable(name = "roleId") String roleId
    ){
        return ResponseUtils.okGenericResponse(
                roleServiceContract.getSpesificRole(roleId),
                "Get spesific role has been successfully"
        );
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<RoleBasicResponse>> createRole(
            @Valid @RequestBody RoleWritingRequest request
    ){
        return ResponseUtils.createdGenericResponse(
                roleServiceContract.createRole(request),
                "The role creation has been successfully"
        );
    }

    @PostMapping("/add/{accountId}")
    public ResponseEntity<GenericRestApiResponse<AccountRoleWritingResponse>> addAccountRole(
            @PathVariable(name = "accountId") String accountId,
            @Valid @RequestBody RoleWritingRequest request
    ) throws JwtTokenException {
        return ResponseUtils.createdGenericResponse(
                accountServiceContract.accountAddRole(accountId, request),
                "The role adding has been successfully"
        );
    }

    @PutMapping("/{roleId}")
    public ResponseEntity<GenericRestApiResponse<RoleBasicResponse>> updateRole(
            @Valid @RequestBody RoleWritingRequest request,
            @PathVariable(name = "roleId") String roleId
    ){
        return ResponseUtils.okGenericResponse(
                roleServiceContract.updateRole(request, roleId),
                "The role update has been successfully"
        );
    }

    @DeleteMapping("/{roleId}")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteRole(
            @PathVariable(name = "roleId") String roleId
    ){
        return ResponseUtils.okGenericResponse(
                roleServiceContract.deleteRole(roleId),
                "The role deletion has been successfully"
        );
    }

    @DeleteMapping("/remove/{accountId}")
    public ResponseEntity<GenericRestApiResponse<AccountRoleWritingResponse>> removeAccountRole(
            @PathVariable(name = "accountId") String accountId,
            @Valid @RequestBody RoleWritingRequest request
    ) throws JwtTokenException{
        return ResponseUtils.okGenericResponse(
                accountServiceContract.accountRemoveRole(accountId, request),
                "The role removing has been successfully"
        );
    }
}
