package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountBasicResponse;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OrderCompleteWritingResponse extends OrderBasicResponse{
    Set<OrderItemBasicResponse> items;
    OrderShipmentBasicResponse shipment;
    Set<OrderPaymentBasicResponse> payments;
    AccountBasicResponse account;
    Set<OrderDiscountBasicResponse> discounts;
}
