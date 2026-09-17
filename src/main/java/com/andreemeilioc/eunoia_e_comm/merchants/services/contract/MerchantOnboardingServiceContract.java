package com.andreemeilioc.eunoia_e_comm.merchants.services.contract;

import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.requests.MerchantOnboardingEssentialRequest;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.requests.MerchantOnboardingRegisterRequest;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.requests.MerchantOnboardingUpdateStatusRequest;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.responses.MerchantOnboardingCompletedResponse;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.responses.MerchantOnboardingEssentialResponse;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Set;

public interface MerchantOnboardingServiceContract {
    Page<MerchantOnboardingEssentialResponse> getAllMerchantOnboardingRequest(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    );
    MerchantOnboardingCompletedResponse getDetailMerchantOnboardingRequest(String merchantOnboardingRequestId);
    MerchantOnboardingEssentialResponse merchantRequestRegister(MerchantOnboardingRegisterRequest request);
    MerchantOnboardingEssentialResponse merchantRequestAccount(MerchantOnboardingEssentialRequest request);
    List<MerchantOnboardingCompletedResponse> getDetailMerchantOnboardingRequestByAccount();
    MerchantOnboardingCompletedResponse updateOnboardingStatus(String merchantOnboardingId, MerchantOnboardingUpdateStatusRequest request);
}
