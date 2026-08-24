package com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReviewProductWritingRequest {
    @NotNull
    @PositiveOrZero
    @Max(5)
    private Integer rating;
    private String comment;
    @NotEmpty
    private String productId;
    private List<String> documents;
}
