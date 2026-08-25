package com.andreemeilioc.eunoia_e_comm.payments.models.dtos.requests;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentWritingRequest {
    @NotEmpty
    @Size(max = 50, message = "maximum characters is up to 25")
    private String paymentMethod;
    @NotNull
    @DecimalMin("0.0")
    private BigDecimal paymentFee;
    @NotNull
    @Pattern(regexp = "^(PERCENTAGE|FIXED)$", message = "the value of payment fee type is either PERCENTAGE or FIXED")
    private String paymentFeeType;
}
