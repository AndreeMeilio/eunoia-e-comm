package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderItem;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostProcessOrderItemResponse {
    private OrderItem orderItem;
    private Product product;
    private BigDecimal quantity;
}
