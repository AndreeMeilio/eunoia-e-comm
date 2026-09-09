package com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.requests;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class MerchantOnboardingUpdateStatusRequest {
    @NotEmpty
    private String reason;
    @NotEmpty
    @Pattern(regexp = "^(ACCEPTED|REJECTED)$", message = "the value of merchant update status is either ACCEPTED or REJECTED")
    private String status;
}
