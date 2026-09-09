package com.andreemeilioc.eunoia_e_comm.merchants.mappers;

import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.requests.MerchantOnboardingEssentialRequest;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.requests.MerchantOnboardingRegisterRequest;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.responses.MerchantOnboardingCompletedResponse;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.responses.MerchantOnboardingEssentialResponse;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.responses.MerchantOnboardingRegisterResponse;
import com.andreemeilioc.eunoia_e_comm.merchants.models.entities.MerchantOnboarding;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface MerchantOnboardingMapper {
    @Mappings({
            @Mapping(source = "account.accountProfile.email", target = "account.email")
    })
    MerchantOnboardingRegisterResponse merchantEntityToRegisterResponse(MerchantOnboarding merchantOnboarding);
    MerchantOnboarding merchantEssentialToEntity(MerchantOnboardingEssentialRequest request);
    MerchantOnboardingEssentialResponse merchantEntityToEssentialResponse(MerchantOnboarding merchantOnboarding);
    @Mappings({
            @Mapping(source = "account.accountProfile.email", target = "account.email"),
            @Mapping(source = "reviewBy.accountProfile.email", target = "reviewBy.email")
    })
    MerchantOnboardingCompletedResponse merchantEntityToCompletedResponse(MerchantOnboarding merchantOnboarding);
}
