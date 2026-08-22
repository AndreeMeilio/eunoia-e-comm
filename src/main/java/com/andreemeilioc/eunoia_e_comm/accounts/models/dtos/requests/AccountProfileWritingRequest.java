package com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountProfileWritingRequest {
    @NotEmpty
    @Email
    private String email;
    @Size(max = 25, message = "maximum character is up to 25")
    private String firstName;
    @Size(max = 25, message = "maximum character is up to 25")
    private String lastName;
    @Size(max = 25, message = "maximum character is up to 25")
    private String alias;
    @Size(max = 13, message = "maximum character is up to 13")
    private String phoneNumber;
}
