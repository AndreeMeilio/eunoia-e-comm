package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.requests;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderEssentialRequest {
    @NotEmpty
    private String addressId;
    @NotEmpty
    private String shipmentId;
    @NotEmpty
    private String paymentId;
    private Set<String> discounts;
}
