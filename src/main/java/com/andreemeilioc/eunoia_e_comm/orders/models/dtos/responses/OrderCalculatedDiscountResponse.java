package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.orders.models.entities.Order;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderDiscount;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderCalculatedDiscountResponse {
    private Order order;
    private List<OrderDiscount> discounts;
}
