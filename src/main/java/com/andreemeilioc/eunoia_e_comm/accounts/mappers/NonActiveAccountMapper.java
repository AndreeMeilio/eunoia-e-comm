package com.andreemeilioc.eunoia_e_comm.accounts.mappers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.NonActiveAccountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.NonActiveAccountLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface NonActiveAccountMapper {
    @Mappings({
            @Mapping(source = "account.accountProfile.email", target = "account.email"),
            @Mapping(source = "actionBy.accountProfile.email", target = "actionBy.email")
    })
    NonActiveAccountBasicResponse nonActiveAccountEntityToBasicResponse(NonActiveAccountLog nonActiveAccountLog);
}
