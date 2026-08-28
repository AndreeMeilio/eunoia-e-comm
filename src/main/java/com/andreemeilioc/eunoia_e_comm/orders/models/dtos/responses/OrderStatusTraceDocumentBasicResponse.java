package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OrderStatusTraceDocumentBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String document;
}
