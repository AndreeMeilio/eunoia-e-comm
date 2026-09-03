package com.andreemeilioc.eunoia_e_comm.discounts.controllers;

import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.requests.DiscountProductAddedRequest;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.requests.DiscountWritingRequest;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses.DiscountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.discounts.services.contract.DiscountServiceContract;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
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
        return ResponseUtils.<DiscountBasicResponse>pageResponse(
                discountServiceContract.getAllDiscount(page, size, sortBy, sortOrder),
                "The request for discounts has been successfully",
                page,
                size,
                sortBy,
                sortOrder
        );
    }

    @GetMapping("/seller/{sellerId}/{discountValueType}")
    public ResponseEntity<GenericPageRestApiResponse<List<DiscountBasicResponse>>> getAllDiscountBySellerAndType(
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", required = false, defaultValue = "discountName") String sortBy,
            @RequestParam(name = "sortOrder", required = false, defaultValue = "asc") String sortOrder,
            @PathVariable(name = "sellerId") String sellerId,
            @PathVariable(name = "discountValueType") String discountValueType
    ){
        return ResponseUtils.<DiscountBasicResponse>pageResponse(
                discountServiceContract.getAllDiscountBySellerAndType(sellerId, discountValueType, page, size, sortBy, sortOrder),
                "The request for discounts has been successfully",
                page,
                size,
                sortBy,
                sortOrder
        );
    }

    @GetMapping("/{discountId}")
    public ResponseEntity<GenericRestApiResponse<DiscountBasicResponse>> getDetailDiscount(@PathVariable(name = "discountId") String discountId){
        return ResponseUtils.<DiscountBasicResponse>okGenericResponse(
                discountServiceContract.getDetailDiscount(discountId),
                "The discount request has been successfully"
        );
    }

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<GenericPageRestApiResponse<List<DiscountBasicResponse>>> getAllDiscountByAccount(
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", required = false, defaultValue = "discountName") String sortBy,
            @RequestParam(name = "sortOrder", required = false, defaultValue = "asc") String sortOrder,
            @PathVariable(name = "sellerId") String sellerId
    ){
        return ResponseUtils.<DiscountBasicResponse>pageResponse(
                discountServiceContract.getAllDiscountByAccount(page, size, sortBy, sortOrder, sellerId),
                "The request for discounts has been successfully",
                page,
                size,
                sortBy,
                sortOrder
        );
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<DiscountBasicResponse>> createDiscount(@Valid @RequestBody DiscountWritingRequest request){
        return ResponseUtils.<DiscountBasicResponse>createdGenericResponse(
                discountServiceContract.createDiscount(request),
                "The discount creation has been successfully"
        );
    }

    @PutMapping("/{discountId}")
    public ResponseEntity<GenericRestApiResponse<DiscountBasicResponse>> updateDiscount(@Valid @RequestBody DiscountWritingRequest request, @PathVariable(name = "discountId") String discountId){
        return ResponseUtils.<DiscountBasicResponse>okGenericResponse(
                discountServiceContract.updateDiscount(request, discountId),
                "The discount update has been successfully"
        );
    }
    @DeleteMapping("/{discountId}")
    public ResponseEntity<GenericRestApiResponse<Boolean>> deleteDiscount(@PathVariable(name = "discountId") String discountId){
        return ResponseUtils.<Boolean>okGenericResponse(
                discountServiceContract.deleteDiscount(discountId),
                "The discount deletion has been successfully"
        );
    }

    @PutMapping("/update-products/{discountId}")
    public ResponseEntity<GenericRestApiResponse<DiscountBasicResponse>> updateProductAllowed(
            @Valid @RequestBody DiscountProductAddedRequest request,
            @PathVariable(name = "discountId") String discountId
    ){
        return ResponseUtils.<DiscountBasicResponse>okGenericResponse(
                discountServiceContract.updateProductAllowedDiscount(request, discountId),
                "The discount product added has been successfully updated"
        );
    }

}
