package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderUpdateStatusResponse extends OrderBasicResponse{
    Set<OrderStatusTraceWithDocumentsResponse> statusTraces;
}
