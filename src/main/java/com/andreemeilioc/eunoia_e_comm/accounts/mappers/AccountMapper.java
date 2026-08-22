package com.andreemeilioc.eunoia_e_comm.accounts.mappers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountEssentialAuthResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountRoleWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface AccountMapper {
    @Mappings({
            @Mapping(source = "accountProfile.email", target = "email")
    })
    AccountBasicResponse accountEntityToBasicResponse(Account account);

    @Mappings({
            @Mapping(source = "accountProfile.email", target = "email"),
            @Mapping(source = "accountRoles", target = "roles")
    })
    AccountRoleWritingResponse accountEntityToAccountRoleWritingResponse(Account account);

    @Mappings({
            @Mapping(source = "accountProfile.email", target = "email"),
            @Mapping(source = "accountRoles", target = "roles")
    })
    AccountEssentialAuthResponse accountEntityToEssentialAuthResponse(Account account);
}
