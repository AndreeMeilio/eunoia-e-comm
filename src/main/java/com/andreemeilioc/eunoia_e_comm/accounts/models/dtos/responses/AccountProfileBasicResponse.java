package com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonPropertyOrder({
        "id",
        "email",
        "firstName",
        "lastName",
        "alias",
        "phoneNumber"
})
public class AccountProfileBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private String alias;
    private String phoneNumber;
}
