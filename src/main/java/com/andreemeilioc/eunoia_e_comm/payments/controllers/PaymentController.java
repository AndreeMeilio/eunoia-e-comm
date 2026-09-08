package com.andreemeilioc.eunoia_e_comm.payments.controllers;

import com.andreemeilioc.eunoia_e_comm.core.requests.PageParam;
import com.andreemeilioc.eunoia_e_comm.core.requests.PageParamRequest;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import com.andreemeilioc.eunoia_e_comm.payments.models.dtos.requests.PaymentWritingRequest;
import com.andreemeilioc.eunoia_e_comm.payments.models.dtos.responses.PaymentBasicResponse;
import com.andreemeilioc.eunoia_e_comm.payments.services.contract.PaymentServiceContract;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    @Autowired
    private PaymentServiceContract paymentServiceContract;

    @GetMapping
    public ResponseEntity<GenericPageRestApiResponse<List<PaymentBasicResponse>>> getAllPayments(
            @PageParam(defaultSortBy = "paymentMethod")PageParamRequest param
    ){
        return ResponseUtils.pageResponse(
                paymentServiceContract.getAllPayment(
                        param.getPage(),
                        param.getSize(),
                        param.getSortBy(),
                        param.getSortOrder()
                ),
                "The payments request has been successfully"
        );
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<GenericRestApiResponse<PaymentBasicResponse>> getDetailPayment(
            @PathVariable(name = "paymentId") String paymentId
    ){
        return ResponseUtils.okGenericResponse(
                paymentServiceContract.detailPayment(paymentId),
                "The payment request has been successfully"
        );
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<PaymentBasicResponse>> createPayment(
            @Valid @RequestBody PaymentWritingRequest request
    ){
        return ResponseUtils.createdGenericResponse(
                paymentServiceContract.createPayment(request),
                "The payment creation has been successfully"
        );
    }

    @PutMapping("/{paymentId}")
    public ResponseEntity<GenericRestApiResponse<PaymentBasicResponse>> updatePayment(
            @Valid @RequestBody PaymentWritingRequest request,
            @PathVariable(name = "paymentId") String paymentId
    ){
        return ResponseUtils.okGenericResponse(
                paymentServiceContract.updatePayment(request, paymentId),
                "The payment update has been successfully"
        );
    }
}
