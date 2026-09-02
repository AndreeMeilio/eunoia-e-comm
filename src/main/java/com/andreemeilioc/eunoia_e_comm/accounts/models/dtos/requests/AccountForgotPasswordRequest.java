package com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountForgotPasswordRequest {
    @NotEmpty
    private String code;
    @NotEmpty
    @Size(min = 3, message = "For password, minimum character allowed is 3")
    private String newPassword;
}
