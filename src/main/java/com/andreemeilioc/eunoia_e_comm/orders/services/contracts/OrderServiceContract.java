package com.andreemeilioc.eunoia_e_comm.orders.services.contracts;

import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.requests.OrderWritingRequest;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses.OrderCompleteWritingResponse;

public interface OrderServiceContract {
    OrderCompleteWritingResponse detailOrder(String orderId);
    OrderCompleteWritingResponse createOrder(OrderWritingRequest request);
}
