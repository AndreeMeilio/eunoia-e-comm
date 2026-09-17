package com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoleWritingRequest {
    @NotEmpty
    @Pattern(regexp = "^(ROLE_ADMIN|ROLE_CUSTOMER|ROLE_SELLER)$", message = "the value of roleName is either ROLE_ADMIN, ROLE_CUSTOMER or ROLE_SELLER")
    private String roleName;
}
