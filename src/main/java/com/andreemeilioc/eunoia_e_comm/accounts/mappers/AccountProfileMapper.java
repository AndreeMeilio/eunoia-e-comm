package com.andreemeilioc.eunoia_e_comm.accounts.mappers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountProfileWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.AccountProfile;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AccountProfileMapper {
    AccountProfile accountProfileWritingDtoToEntity(AccountProfileWritingRequest accountProfileWritingRequest);
    AccountProfileBasicResponse accountEntityToBasicReadingResponse(AccountProfile accountProfile);
}
