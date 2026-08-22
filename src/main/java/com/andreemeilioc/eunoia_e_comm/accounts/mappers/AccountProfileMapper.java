package com.andreemeilioc.eunoia_e_comm.accounts.mappers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountProfileWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.AccountProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface AccountProfileMapper {
    AccountProfile accountProfileWritingDtoToEntity(AccountProfileWritingRequest accountProfileWritingRequest);

    @Mappings({
            @Mapping(source = "account", target = "account"),
            @Mapping(source = "email", target = "account.email")
    })
    AccountProfileWritingResponse accountEntityToWritingResponseDto(AccountProfile accountProfile);

    AccountProfileBasicResponse accountEntityToBasicReadingResponse(AccountProfile accountProfile);
}
