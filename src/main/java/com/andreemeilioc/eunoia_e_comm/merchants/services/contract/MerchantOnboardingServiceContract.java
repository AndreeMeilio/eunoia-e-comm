package com.andreemeilioc.eunoia_e_comm.merchants.services.contract;

import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.requests.MerchantOnboardingEssentialRequest;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.requests.MerchantOnboardingRegisterRequest;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.requests.MerchantOnboardingUpdateStatusRequest;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.responses.MerchantOnboardingCompletedResponse;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.responses.MerchantOnboardingEssentialResponse;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.responses.MerchantOnboardingRegisterResponse;
import com.andreemeilioc.eunoia_e_comm.merchants.models.enums.MerchantOnboardingStatus;
import org.springframework.data.domain.Page;

public interface MerchantOnboardingServiceContract {
    Page<MerchantOnboardingEssentialResponse> getAllMerchantOnboardingRequest(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    );
    MerchantOnboardingCompletedResponse getDetailMerchantOnboardingRequest(String merchantOnboardingRequestId);
    MerchantOnboardingRegisterResponse merchantRequestRegister(MerchantOnboardingRegisterRequest request);
    MerchantOnboardingRegisterResponse merchantRequestAccount(MerchantOnboardingEssentialRequest request);
    MerchantOnboardingCompletedResponse getDetailMerchantOnboardingRequestByAccount();
    MerchantOnboardingCompletedResponse updateOnboardingStatus(String merchantOnboardingId, MerchantOnboardingUpdateStatusRequest request);
}
