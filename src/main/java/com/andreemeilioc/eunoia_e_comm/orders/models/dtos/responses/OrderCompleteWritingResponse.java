package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountBasicResponse;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderCompleteWritingResponse extends OrderBasicResponse{
    Set<OrderItemBasicResponse> items;
    OrderShipmentBasicResponse shipment;
    Set<OrderPaymentBasicResponse> payments;
    AccountBasicResponse account;
    Set<OrderDiscountBasicResponse> discounts;
    Set<OrderStatusTraceBasicResponse> statusTraces;
}
