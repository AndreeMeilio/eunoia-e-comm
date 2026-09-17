package com.andreemeilioc.eunoia_e_comm.merchants.controllers;

import com.andreemeilioc.eunoia_e_comm.core.requests.PageParam;
import com.andreemeilioc.eunoia_e_comm.core.requests.PageParamRequest;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.requests.MerchantOnboardingRegisterRequest;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.requests.MerchantOnboardingUpdateStatusRequest;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.responses.MerchantOnboardingCompletedResponse;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.responses.MerchantOnboardingEssentialResponse;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.responses.MerchantOnboardingRegisterResponse;
import com.andreemeilioc.eunoia_e_comm.merchants.services.contract.MerchantOnboardingServiceContract;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/merchants/onboarding")
public class MerchantOnboardingController {

    private final MerchantOnboardingServiceContract merchantOnboardingServiceContract;

    @GetMapping
    public ResponseEntity<GenericPageRestApiResponse<List<MerchantOnboardingEssentialResponse>>> getAllMerchantOnboardingRequest(
            @PageParam(defaultSortOrder = "desc", defaultSortBy = "requestedAt")PageParamRequest param
    ){
        return ResponseUtils.pageResponse(
                merchantOnboardingServiceContract.getAllMerchantOnboardingRequest(
                        param.getPage(),
                        param.getSize(),
                        param.getSortBy(),
                        param.getSortOrder()
                ),
                "Get all merchant onboarding request has been successfully"
        );
    }
    @GetMapping("/me")
    public ResponseEntity<GenericRestApiResponse<List<MerchantOnboardingCompletedResponse>>> getDetailMerchantByAccount(){
        return ResponseUtils.okGenericResponse(
                merchantOnboardingServiceContract.getDetailMerchantOnboardingRequestByAccount(),
                "The merchant onboarding detail request has been successfully"
        );
    }

    @GetMapping("/{merchantOnboardingRequestId}")
    public ResponseEntity<GenericRestApiResponse<MerchantOnboardingCompletedResponse>> getDetailMerchantOnboardingRequest(
            @PathVariable(name = "merchantOnboardingRequestId") String id
    ){
        return ResponseUtils.okGenericResponse(
                merchantOnboardingServiceContract.getDetailMerchantOnboardingRequest(id),
                "The merchant onboarding detail request has been successfully"
        );
    }

    @PostMapping("/register")
    public ResponseEntity<GenericRestApiResponse<MerchantOnboardingEssentialResponse>> registerMerchantRequest(
            @Valid @RequestBody MerchantOnboardingRegisterRequest request
    ){
        return ResponseUtils.createdGenericResponse(
                merchantOnboardingServiceContract.merchantRequestRegister(request),
                "The merchant registration request has been created, please wait for admin to review your request"
        );
    }

    @PostMapping("/request")
    public ResponseEntity<GenericRestApiResponse<MerchantOnboardingEssentialResponse>> accountMerchantRequest(
            @Valid @RequestBody MerchantOnboardingRegisterRequest request
    ){
        return ResponseUtils.createdGenericResponse(
                merchantOnboardingServiceContract.merchantRequestAccount(request),
                "The merchant request has been created, please wait for admin to review your request"
        );
    }

    @PutMapping("/{merchantOnboardingRequestId}")
    public ResponseEntity<GenericRestApiResponse<MerchantOnboardingCompletedResponse>> updateStatusMerchantOnboarding(
            @PathVariable(name = "merchantOnboardingRequestId") String merchantOnboardingRequestId,
            @Valid @RequestBody MerchantOnboardingUpdateStatusRequest request
    ){
        return ResponseUtils.createdGenericResponse(
                merchantOnboardingServiceContract.updateOnboardingStatus(merchantOnboardingRequestId, request),
                "Update status merchant onboarding success"
        );
    }
}
