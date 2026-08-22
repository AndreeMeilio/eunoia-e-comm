package com.andreemeilioc.eunoia_e_comm.accounts.mappers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AccountMapper {
    AccountBasicResponse accountEntityToBasicResponse(Account account);
}
