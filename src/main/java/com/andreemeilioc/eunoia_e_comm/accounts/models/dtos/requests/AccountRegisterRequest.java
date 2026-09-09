package com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountRegisterRequest {
    @NotEmpty
    @Size(min = 3, max = 25, message = "For username, minimum character allowed is 3 and maximum character allowed is 25")
    private String username;
    @NotEmpty
    @Size(min = 3, message = "For password, minimum character allowed is 3")
    private String password;
    @NotEmpty
    @Email
    private String email;
}
