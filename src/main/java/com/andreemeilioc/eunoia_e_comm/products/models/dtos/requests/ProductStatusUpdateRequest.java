package com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductStatusUpdateRequest {
    @NotEmpty
    private String productId;
    @Pattern(regexp = "^(ACTIVE|DEACTIVATED)$", message = "the value of Product Status is either ACTIVE or DEACTIVATED")
    private String status;
}
