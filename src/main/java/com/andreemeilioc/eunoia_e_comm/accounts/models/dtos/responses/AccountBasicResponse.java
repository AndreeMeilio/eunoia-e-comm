package com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

@Getter @Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({
        "id",
        "username",
        "email",
        "isDisabled",
        "isBlacklisted"
})
public class AccountBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String username;
    private String email;
    private Boolean isDisabled;
    private Boolean isBlacklisted;
    private Boolean isVerified;
}
