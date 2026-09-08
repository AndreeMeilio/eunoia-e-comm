package com.andreemeilioc.eunoia_e_comm.accounts.mappers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountAddressWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Address;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface AccountAddressMapper {

    Address accountAddressWritingRequestToEntity(AccountAddressWritingRequest request);

    @Mappings({
            @Mapping(source = "account.accountProfile.email", target = "account.email"),
    })
    AccountAddressWritingResponse accountAddressEntityToWritingResponseDto(Address address);
    AccountAddressBasicResponse accountAddressEntityToBasicResponseDto(Address address);

}
