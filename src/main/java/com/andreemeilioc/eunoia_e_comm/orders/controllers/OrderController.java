package com.andreemeilioc.eunoia_e_comm.orders.controllers;

import com.andreemeilioc.eunoia_e_comm.core.requests.PageParam;
import com.andreemeilioc.eunoia_e_comm.core.requests.PageParamRequest;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.requests.*;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses.*;
import com.andreemeilioc.eunoia_e_comm.orders.services.contracts.OrderServiceContract;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.CategoryBasicResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderServiceContract orderServiceContract;

    @GetMapping("/account")
    public ResponseEntity<GenericPageRestApiResponse<List<OrderBasicResponse>>> getAllOrderByAccount(
            @PageParam(defaultSortBy = "orderTime", defaultSortOrder = "desc") PageParamRequest param,
            @RequestParam(name = "status", required = false, defaultValue = "ALL") String status
    ){
        return ResponseUtils.pageResponse(
                orderServiceContract.getAllOrdersByAccount(param.getPage(), param.getSize(), param.getSortBy(), param.getSortOrder(), status),
                "The request for orders has been successfully"
        );
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<GenericRestApiResponse<OrderCompleteWritingResponse>> getDetailOrder(@PathVariable(name = "orderId") String orderId){
        return ResponseUtils.okGenericResponse(
                orderServiceContract.detailOrder(orderId),
                "The order detail request has been successfully"
        );
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<OrderCompleteWritingResponse>> createOrder(@Valid @RequestBody OrderWritingRequest request){
        return ResponseUtils.createdGenericResponse(
                orderServiceContract.createOrder(request),
                "The order creation has been successfully"
        );
    }

    @PostMapping("/cart/submit")
    public ResponseEntity<GenericRestApiResponse<OrderCompleteWritingResponse>> createOrderFromCart(@Valid @RequestBody OrderEssentialRequest request){
        return ResponseUtils.createdGenericResponse(
                orderServiceContract.createOrderFromCart(request),
                "The order creation from cart has been successfully"
        );
    }

    @PostMapping("/payment/{paymentId}/check")
    public ResponseEntity<GenericRestApiResponse<OrderPaymentBasicResponse>> orderPaymentCheckStatus(
            @PathVariable(name = "paymentId") String paymentId, @Valid @RequestBody OrderPaymentCheckStatusRequest request){
        return ResponseUtils.okGenericResponse(
                orderServiceContract.orderPaymentCheckStatus(paymentId, request),
                "The order payment check status has been successfully"
        );
    }

    @PostMapping("/payment/generate")
    public ResponseEntity<GenericRestApiResponse<OrderPaymentBasicResponse>> orderPaymentGenerate(@Valid @RequestBody OrderGenerateNewPaymentRequest request){
        return ResponseUtils.createdGenericResponse(
                orderServiceContract.orderGenerateNewPayment(request),
                "The order payment creation has been successfully"
        );
    }

    @PutMapping("/{orderId}/status/update")
    public ResponseEntity<GenericRestApiResponse<OrderBasicResponse>> orderUpdateStatus(
            @PathVariable(name = "orderId") String orderId,
            @Valid @RequestPart("orderUpdateStatus") OrderUpdateStatusRequest request,
            @RequestPart(value = "documents", required = false) List<MultipartFile> documents
    ){
        return ResponseUtils.okGenericResponse(
                orderServiceContract.orderUpdateStatus(orderId, request, documents),
                "The order status update has been successfully"
        );
    }

    @GetMapping("/{orderId}/status/all")
    public ResponseEntity<GenericRestApiResponse<List<OrderStatusTraceWithDocumentsResponse>>> getAllOrderStatusTraceByOrder(@PathVariable(name = "orderId") String orderId){
        return ResponseUtils.okGenericResponse(
                orderServiceContract.viewOrderStatusTraceByOrder(orderId),
                "The order status traces request has been successfully"
        );
    }

    @GetMapping("/status/{statusTraceId}/view")
    public ResponseEntity<GenericRestApiResponse<OrderStatusTraceWithDocumentsResponse>> getDetailStatusTrace(@PathVariable(name = "statusTraceId") String statusTraceId){
        return ResponseUtils.okGenericResponse(
                orderServiceContract.getDetailStatusTrace(statusTraceId),
                "The order status detail request has been successfully"
        );
    }

    @PostMapping("/status/{statusTraceId}/document/add")
    public ResponseEntity<GenericRestApiResponse<OrderStatusTraceWithDocumentsResponse>> addOrderStatusTraceDocuments(
            @PathVariable(name = "statusTraceId") String statusTraceId,
            @RequestPart("documents") List<MultipartFile> documents
    ){
        return ResponseUtils.createdGenericResponse(
                orderServiceContract.addOrderStatusTraceDocuments(statusTraceId, documents),
                "The order status documents addition has been successfully"
        );
    }

    @DeleteMapping("/status/{statusTraceId}/document/clear")
    public ResponseEntity<GenericRestApiResponse<Boolean>> addOrderStatusTraceDocuments(@PathVariable(name = "statusTraceId") String statusTraceId){
        return ResponseUtils.okGenericResponse(
                orderServiceContract.clearOrderStatusTraceDocuments(statusTraceId),
                "The order status documents clearing has been successfully"
        );
    }

    @DeleteMapping("/status/{statusTraceId}/document")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteOrderStatusDocument(@PathVariable(name = "statusTraceId") String statusTraceId){
        return ResponseUtils.okGenericResponse(
                orderServiceContract.deleteOrderStatusTraceDocuments(statusTraceId),
                "The order status document deletion has been successfully"
        );
    }

    @GetMapping("/status/document/view/{fileName}")
    public ResponseEntity<Resource> viewReviewProductDocumentView(@PathVariable(name = "fileName") String fileName){
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .body(orderServiceContract.viewOrderStatusTraceDocument(fileName));
    }

    @DeleteMapping("/status/cancel")
    public ResponseEntity<GenericRestApiResponse<OrderCancelationResponse>> cancelStatusOrder(@Valid @RequestBody OrderCancelationRequest request){
        return ResponseUtils.okGenericResponse(
                orderServiceContract.cancelOrder(request),
                "The order cancelation has been successfully"
        );
    }

}
