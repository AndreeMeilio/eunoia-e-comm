package com.andreemeilioc.eunoia_e_comm.orders.controllers;

import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.requests.*;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses.OrderBasicResponse;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses.OrderCompleteWritingResponse;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses.OrderPaymentBasicResponse;
import com.andreemeilioc.eunoia_e_comm.orders.services.contracts.OrderServiceContract;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.CategoryBasicResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<GenericRestApiResponse<OrderBasicResponse>> orderUpdateStatus(@Valid @RequestBody OrderUpdateStatusRequest request){
        return ResponseUtils.okGenericResponse(
                orderServiceContract.orderUpdateStatus(request),
                "The order status update has been successfully"
        );
    }

}
