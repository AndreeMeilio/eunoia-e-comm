package com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonPropertyOrder({
        "id",
        "country",
        "province",
        "city",
        "street",
        "postalCode",
        "alias",
        "latitude",
        "longitude",
        "isDefault"
})
public class AccountAddressBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String country;
    private String province;
    private String city;
    private String street;
    private String postalCode;
    private String alias;
    private Double latitude;
    private Double longitude;
    private Boolean isDefault;
}
