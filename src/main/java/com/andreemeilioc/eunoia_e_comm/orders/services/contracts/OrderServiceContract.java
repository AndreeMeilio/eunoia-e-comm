package com.andreemeilioc.eunoia_e_comm.orders.services.contracts;

import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.requests.OrderGenerateNewPaymentRequest;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.requests.OrderPaymentCheckStatusRequest;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.requests.OrderUpdateStatusRequest;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.requests.OrderWritingRequest;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses.OrderBasicResponse;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses.OrderCompleteWritingResponse;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses.OrderPaymentBasicResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface OrderServiceContract {
    OrderCompleteWritingResponse detailOrder(String orderId);
    OrderCompleteWritingResponse createOrder(OrderWritingRequest request);
    Page<OrderBasicResponse> getAllOrdersByAccount(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder,
            String status
    );

    OrderPaymentBasicResponse orderPaymentCheckStatus(OrderPaymentCheckStatusRequest request);
    OrderPaymentBasicResponse orderGenerateNewPayment(OrderGenerateNewPaymentRequest request);

    OrderBasicResponse orderUpdateStatus(OrderUpdateStatusRequest request);
}
