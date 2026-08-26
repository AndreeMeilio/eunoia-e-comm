package com.andreemeilioc.eunoia_e_comm.carts.models.dtos.requests;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartItemQuantityWritingRequest {
    @NotEmpty
    private String cartItemId;
    @NotNull
    @DecimalMin("0.0")
    private BigDecimal quantity;
    private String discountId;
}
