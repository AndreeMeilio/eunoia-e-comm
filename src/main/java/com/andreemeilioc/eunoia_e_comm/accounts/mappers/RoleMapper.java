package com.andreemeilioc.eunoia_e_comm.accounts.mappers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.RoleBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Role;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    RoleBasicResponse roleEntityToResponseDto(Role role);
}
