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
    @Pattern(regexp = "^(ADMIN|CUSTOMER|SELLER)$", message = "the value of roleName is either ADMIN, CUSTOMER or SELLER")
    private String roleName;
}
