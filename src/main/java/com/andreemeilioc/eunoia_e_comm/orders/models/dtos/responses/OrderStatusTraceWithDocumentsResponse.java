package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderStatusTrace;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderStatusTraceDocument;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusTraceWithDocumentsResponse extends OrderStatusTraceBasicResponse {
    Set<OrderStatusTraceDocumentBasicResponse> documents;
}
