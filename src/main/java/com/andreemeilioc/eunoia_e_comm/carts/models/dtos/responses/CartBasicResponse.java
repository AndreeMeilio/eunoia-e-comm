package com.andreemeilioc.eunoia_e_comm.carts.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountBasicResponse;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonPropertyOrder({
        "id",
        "totalItems",
        "totalPrices",
        "account"
})
public class CartBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private AccountBasicResponse account;
    private Integer totalItems;
    private BigDecimal totalPrices;
}
