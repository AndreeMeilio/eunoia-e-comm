package com.andreemeilioc.eunoia_e_comm.discounts.controllers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.RoleBasicResponse;
import com.andreemeilioc.eunoia_e_comm.core.enums.RestApiStatusEnum;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.requests.DiscountWritingRequest;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses.DiscountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.discounts.services.contract.DiscountServiceContract;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/discounts")
public class DiscountController {

    @Autowired
    private DiscountServiceContract discountServiceContract;

    @GetMapping
    public ResponseEntity<GenericPageRestApiResponse<List<DiscountBasicResponse>>> getAllDiscount(
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", required = false, defaultValue = "discountName") String sortBy,
            @RequestParam(name = "sortOrder", required = false, defaultValue = "asc") String sortOrder
    ){
        Page<DiscountBasicResponse> discounts = discountServiceContract.getAllDiscount(page, size, sortBy, sortOrder);

        final GenericPageRestApiResponse<List<DiscountBasicResponse>> response = new GenericPageRestApiResponse<>(
                RestApiStatusEnum.success,
                "The request for discounts has been successfully",
                discounts.getContent(),
                discounts.getTotalElements(),
                discounts.getTotalPages(),
                page,
                size,
                sortBy,
                sortOrder
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{discountId}")
    public ResponseEntity<GenericRestApiResponse<DiscountBasicResponse>> getDetailDiscount(@PathVariable(name = "discountId") String discountId){
        final GenericRestApiResponse<DiscountBasicResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The discount creation has been successfully",
                discountServiceContract.getDetailDiscount(discountId)
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/account")
    public ResponseEntity<GenericPageRestApiResponse<List<DiscountBasicResponse>>> getAllDiscountByAccount(
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", required = false, defaultValue = "discountName") String sortBy,
            @RequestParam(name = "sortOrder", required = false, defaultValue = "asc") String sortOrder
    ){
        Page<DiscountBasicResponse> discounts = discountServiceContract.getAllDiscountByAccount(page, size, sortBy, sortOrder);

        final GenericPageRestApiResponse<List<DiscountBasicResponse>> response = new GenericPageRestApiResponse<>(
                RestApiStatusEnum.success,
                "The request for discounts has been successfully",
                discounts.getContent(),
                discounts.getTotalElements(),
                discounts.getTotalPages(),
                page,
                size,
                sortBy,
                sortOrder
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<DiscountBasicResponse>> createDiscount(@Valid @RequestBody DiscountWritingRequest request){
        final GenericRestApiResponse<DiscountBasicResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The discount creation has been successfully",
                discountServiceContract.createDiscount(request)
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{discountId}")
    public ResponseEntity<GenericRestApiResponse<DiscountBasicResponse>> updateDiscount(@Valid @RequestBody DiscountWritingRequest request, @PathVariable(name = "discountId") String discountId){
        final GenericRestApiResponse<DiscountBasicResponse> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The discount update has been successfully",
                discountServiceContract.updateDiscount(request, discountId)
        );

        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/{discountId}")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteDiscount(@PathVariable(name = "discountId") String discountId){
        final GenericRestApiResponse<Boolean> response = new GenericRestApiResponse<>(
                RestApiStatusEnum.success,
                "The discount deletion has been successfully",
                discountServiceContract.deleteDiscount(discountId)
        );

        return ResponseEntity.ok(response);
    }

}
