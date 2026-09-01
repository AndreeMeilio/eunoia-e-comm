package com.andreemeilioc.eunoia_e_comm.orders.services.contracts;

import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.requests.*;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses.*;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderStatusTrace;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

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

    OrderUpdateStatusResponse orderUpdateStatus(OrderUpdateStatusRequest request, List<MultipartFile> documents);

    OrderCompleteWritingResponse createOrderFromCart(OrderEssentialRequest request);

    OrderStatusTraceWithDocumentsResponse getDetailStatusTrace(String statusTraceId);

    OrderStatusTraceWithDocumentsResponse addOrderStatusTraceDocuments(String statusTraceId, List<MultipartFile> documents);

    Boolean clearOrderStatusTraceDocuments(String statusTraceId);

    Boolean deleteOrderStatusTraceDocuments(String statusTraceDocumentId);
    Resource viewOrderStatusTraceDocument(String fileName);

    OrderCancelationResponse cancelOrder(OrderCancelationRequest request);
}
