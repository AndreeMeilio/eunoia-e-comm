package com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.requests;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountRegisterRequest;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class MerchantOnboardingRegisterRequest extends MerchantOnboardingEssentialRequest{
    private AccountRegisterRequest account;
}
