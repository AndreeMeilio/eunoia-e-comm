package com.andreemeilioc.eunoia_e_comm.accounts.mappers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountProfileWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileBasicReadingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountProfileWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.AccountProfile;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AccountProfileMapper {
    AccountProfile accountProfileWritingDtoToEntity(AccountProfileWritingRequest accountProfileWritingRequest);

    AccountProfileWritingResponse accountEntityToWritingResponseDto(AccountProfile accountProfile);

    AccountProfileBasicReadingResponse accountEntityToBasicReadingResponse(AccountProfile accountProfile);
}
