package com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductWritingRequest {
    @NotEmpty
    @Size(max = 25, message = "maximum characters is up to 25")
    private String productName;
    private String description;
    @NotNull
    @DecimalMin("0.0")
    private BigDecimal unitPrice;
    @NotNull
    @DecimalMin("0.0")
    private BigDecimal stock;
    @Pattern(regexp = "^(ACTIVE|DEACTIVATED)$", message = "the value of Product Status is either ACTIVE or DEACTIVATED")
    private String status;
    private String image;
    private String categoryId;
}
