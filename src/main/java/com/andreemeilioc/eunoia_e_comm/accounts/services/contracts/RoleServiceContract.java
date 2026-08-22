package com.andreemeilioc.eunoia_e_comm.accounts.services.contracts;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.RoleWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountRoleWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.RoleBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.RoleNameEnum;
import org.springframework.data.domain.Page;

import java.util.List;

public interface RoleServiceContract {
    Page<RoleBasicResponse> getAllRoles(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    );
    RoleBasicResponse getSpesificRole(String id);
    RoleBasicResponse createRole(RoleWritingRequest request);
    RoleBasicResponse updateRole(RoleWritingRequest request, String id);
    Boolean deleteRole(String id);
}
