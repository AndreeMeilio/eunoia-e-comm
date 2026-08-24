package com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryWritingRequest {
    @NotEmpty
    private String categoryName;
}
