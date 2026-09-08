package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import lombok.*;

import java.util.Set;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OrderStatusTraceWithDocumentsResponse extends OrderStatusTraceBasicResponse {
    Set<OrderStatusTraceDocumentBasicResponse> documents;
}
