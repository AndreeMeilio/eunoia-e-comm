package com.andreemeilioc.eunoia_e_comm.orders.controllers;

import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.requests.OrderWritingRequest;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses.OrderCompleteWritingResponse;
import com.andreemeilioc.eunoia_e_comm.orders.services.contracts.OrderServiceContract;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderServiceContract orderServiceContract;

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

}
