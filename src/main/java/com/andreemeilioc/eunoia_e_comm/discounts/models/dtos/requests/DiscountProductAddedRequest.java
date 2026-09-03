package com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.requests;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class DiscountProductAddedRequest {
    @Pattern(regexp = "^(ALL|NONE|INCLUDE|EXCLUDE)$", message = "the value of productAddedType is either ALL, NONE, INCLUDE, OR EXCLUDE")
    private String productAddedType;
    private List<String> products;
}
