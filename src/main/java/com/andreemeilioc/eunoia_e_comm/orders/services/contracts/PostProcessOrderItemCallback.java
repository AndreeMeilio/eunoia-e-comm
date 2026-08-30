package com.andreemeilioc.eunoia_e_comm.orders.services.contracts;

import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses.PostProcessOrderItemResponse;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderItem;

@FunctionalInterface
public interface PostProcessOrderItemCallback {
    void execute(PostProcessOrderItemResponse postObject);
}
