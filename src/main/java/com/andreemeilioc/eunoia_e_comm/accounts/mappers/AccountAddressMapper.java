package com.andreemeilioc.eunoia_e_comm.accounts.mappers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountAddressWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Address;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AccountAddressMapper {

    Address accountAddressWritingRequestToEntity(AccountAddressWritingRequest request);

    AccountAddressBasicResponse accountAddressEntityToBasicResponseDto(Address address);

}
