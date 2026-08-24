package com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses;

import lombok.*;

import java.util.Set;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ReviewProductWithDocumentResponse extends ReviewProductBasicResponse{
    private Set<ReviewProductDocumentBasicResponse> documents;
}
