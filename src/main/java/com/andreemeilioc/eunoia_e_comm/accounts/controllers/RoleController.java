package com.andreemeilioc.eunoia_e_comm.accounts.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.RoleWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountRoleWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.RoleBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.RoleServiceContract;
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
        return ResponseUtils.<RoleBasicResponse>pageResponse(
                roleServiceContract.getAllRoles(page, size, sortBy, sortOrder),
                "The request for roles has been successfully",
                page,
                size,
                sortBy,
                sortOrder
        );
    }

    @GetMapping("/{roleId}")
    public ResponseEntity<GenericRestApiResponse<RoleBasicResponse>> getSpesificRole(@PathVariable(name = "roleId") String roleId){
        return ResponseUtils.<RoleBasicResponse>okGenericResponse(
                roleServiceContract.getSpesificRole(roleId),
                "Get spesific role has been successfully"
        );
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<RoleBasicResponse>> createRole(@Valid @RequestBody RoleWritingRequest request){
        return ResponseUtils.<RoleBasicResponse>createdGenericResponse(
                roleServiceContract.createRole(request),
                "The role creation has been successfully"
        );
    }

    @PutMapping("/{roleId}")
    public ResponseEntity<GenericRestApiResponse<RoleBasicResponse>> updateRole(@Valid @RequestBody RoleWritingRequest request, @PathVariable(name = "roleId") String roleId){
        return ResponseUtils.<RoleBasicResponse>okGenericResponse(
                roleServiceContract.updateRole(request, roleId),
                "The role update has been successfully"
        );
    }

    @DeleteMapping("/{roleId}")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteRole(@PathVariable(name = "roleId") String roleId){
        return ResponseUtils.<Boolean>okGenericResponse(
                roleServiceContract.deleteRole(roleId),
                "The role deletion has been successfully"
        );
    }

    @PostMapping("/add")
    public ResponseEntity<GenericRestApiResponse<AccountRoleWritingResponse>> addAccountRole(@Valid @RequestBody RoleWritingRequest request) throws JwtTokenException {
        return ResponseUtils.<AccountRoleWritingResponse>createdGenericResponse(
                accountServiceContract.accountAddRole(request),
                "The role adding has been successfully"
        );
    }

    @DeleteMapping("/remove")
    public ResponseEntity<GenericRestApiResponse<AccountRoleWritingResponse>> removeAccountRole(@Valid @RequestBody RoleWritingRequest request) throws JwtTokenException{
        return ResponseUtils.<AccountRoleWritingResponse>okGenericResponse(
                accountServiceContract.accountRemoveRole(request),
                "The role removing has been successfully"
        );
    }
}
