package com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses;

import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CategoryBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String categoryName;
    private String categoryDescription;
}
