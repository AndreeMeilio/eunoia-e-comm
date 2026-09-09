package com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountBasicResponse;
import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MerchantOnboardingCompletedResponse extends MerchantOnboardingEssentialResponse{
    private AccountBasicResponse account;
    private AccountBasicResponse reviewBy;
}
