package com.andreemeilioc.eunoia_e_comm.orders.controllers;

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
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", required = false, defaultValue = "orderTime") String sortBy,
            @RequestParam(name = "sortOrder", required = false, defaultValue = "desc") String sortOrder,
            @RequestParam(name = "status", required = false, defaultValue = "ALL") String status
    ){
        return ResponseUtils.<OrderBasicResponse> pageResponse(
                orderServiceContract.getAllOrdersByAccount(page, size, sortBy, sortOrder, status),
                "The request for orders has been successfully",
                page,
                size,
                sortBy,
                sortOrder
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

    @PostMapping("/payment/check")
    public ResponseEntity<GenericRestApiResponse<OrderPaymentBasicResponse>> orderPaymentCheckStatus(@Valid @RequestBody OrderPaymentCheckStatusRequest request){
        return ResponseUtils.okGenericResponse(
                orderServiceContract.orderPaymentCheckStatus(request),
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

    @PutMapping("/status/update")
    public ResponseEntity<GenericRestApiResponse<OrderBasicResponse>> orderUpdateStatus(
            @Valid @RequestPart("orderUpdateStatus") OrderUpdateStatusRequest request,
            @RequestPart(value = "documents", required = false) List<MultipartFile> documents
    ){
        return ResponseUtils.okGenericResponse(
                orderServiceContract.orderUpdateStatus(request, documents),
                "The order status update has been successfully"
        );
    }

    @GetMapping("/status/view/order/{orderId}")
    public ResponseEntity<GenericRestApiResponse<List<OrderStatusTraceWithDocumentsResponse>>> getAllOrderStatusTraceByOrder(@PathVariable(name = "orderId") String orderId){
        return ResponseUtils.okGenericResponse(
                orderServiceContract.viewOrderStatusTraceByOrder(orderId),
                "The order status traces request has been successfully"
        );
    }

    @GetMapping("/status/view/{statusTraceId}")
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

    @DeleteMapping("/status/document/{statusTraceId}")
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
