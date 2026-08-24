package com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonPropertyOrder({
        "id",
        "document"
})
public class ReviewProductDocumentBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String document;
}
