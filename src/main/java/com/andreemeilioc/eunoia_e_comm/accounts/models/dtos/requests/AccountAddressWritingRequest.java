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
public class AccountAddressWritingRequest {
    @NotEmpty
    @Size(max = 25, message = "maximum character is up to 25")
    private String country;
    @NotEmpty
    @Size(max = 50, message = "maximum character is up to 50")
    private String province;
    @NotEmpty
    @Size(max = 50, message = "maximum character is up to 50")
    private String city;
    @NotEmpty
    @Size(max = 50, message = "maximum character is up to 50")
    private String street;
    @NotEmpty
    @Size(max = 8, message = "maximum character is up to 8")
    private String postalCode;
    @Size(max = 25, message = "maximum character is up to 25")
    private String alias;
    private Double latitude;
    private Double longitude;
}
