package com.andreemeilioc.eunoia_e_comm.merchants.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Role;
import com.andreemeilioc.eunoia_e_comm.accounts.models.enums.RoleNameEnum;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.BussinessRequirementInvalidException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.merchants.mappers.MerchantOnboardingMapper;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.requests.MerchantOnboardingEssentialRequest;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.requests.MerchantOnboardingRegisterRequest;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.requests.MerchantOnboardingUpdateStatusRequest;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.responses.MerchantOnboardingCompletedResponse;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.responses.MerchantOnboardingEssentialResponse;
import com.andreemeilioc.eunoia_e_comm.merchants.models.dtos.responses.MerchantOnboardingRegisterResponse;
import com.andreemeilioc.eunoia_e_comm.merchants.models.entities.MerchantOnboarding;
import com.andreemeilioc.eunoia_e_comm.merchants.models.enums.MerchantOnboardingStatus;
import com.andreemeilioc.eunoia_e_comm.merchants.repositories.MerchantOnboardingRepository;
import com.andreemeilioc.eunoia_e_comm.merchants.services.contract.MerchantOnboardingServiceContract;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class MerchantOnboardingServiceImpl implements MerchantOnboardingServiceContract {
    @Autowired
    private MerchantOnboardingRepository merchantOnboardingRepository;
    @Autowired
    private AccountServiceContract accountServiceContract;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private MerchantOnboardingMapper merchantOnboardingMapper;
    @Autowired
    private AuthUtils authUtils;

    @Override
    public Page<MerchantOnboardingEssentialResponse> getAllMerchantOnboardingRequest(Integer page, Integer size, String sortBy, String sortOrder) {
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        final Page<MerchantOnboarding> merchantOnboardingRequestPage = merchantOnboardingRepository.findAll(pageable);
        return merchantOnboardingRequestPage.map(merchant -> merchantOnboardingMapper.merchantEntityToEssentialResponse(merchant));
    }

    @Override
    public MerchantOnboardingCompletedResponse getDetailMerchantOnboardingRequest(String merchantOnboardingRequestId) {
        final MerchantOnboarding merchantOnboarding = merchantOnboardingRepository.findById(merchantOnboardingRequestId).orElseThrow(
                () -> new ResourceNotFoundException("Merchant onboarding request with id " + merchantOnboardingRequestId + " has not found")
        );
        return merchantOnboardingMapper.merchantEntityToCompletedResponse(merchantOnboarding);
    }

    @Transactional
    @Override
    public MerchantOnboardingRegisterResponse merchantRequestRegister(MerchantOnboardingRegisterRequest request) {
        AccountBasicResponse accountCreation;
        try {
            accountCreation = accountServiceContract.registerAccount(request.getAccount(), null);
        } catch (BussinessRequirementInvalidException e){
            throw new BussinessRequirementInvalidException("Account already exists. please login first");
        }
        final Account account = accountRepository.getReferenceById(accountCreation.getId());

        return processMerchantOnboardingRequest(account, request);
    }

    @Override
    public MerchantOnboardingRegisterResponse merchantRequestAccount(MerchantOnboardingEssentialRequest request) {
        final Account account = authUtils.getActiveAccount();

        return processMerchantOnboardingRequest(account, request);
    }

    @Override
    public MerchantOnboardingCompletedResponse getDetailMerchantOnboardingRequestByAccount() {
        final Account account = authUtils.getActiveAccount();
        return merchantOnboardingMapper.merchantEntityToCompletedResponse(
                merchantOnboardingRepository.findFirstByAccountOrderByRequestedAtDesc(account).orElseThrow(
                        () -> new ResourceNotFoundException("You don't have merchant onboarding request")
                )
        );
    }

    @Transactional
    @Override
    public MerchantOnboardingCompletedResponse updateOnboardingStatus(String merchantOnboardingId, MerchantOnboardingUpdateStatusRequest request) {
        final Account reviewBy = authUtils.getActiveAccount();
        MerchantOnboarding merchantOnboarding = merchantOnboardingRepository.findById(merchantOnboardingId).orElseThrow(
                () -> new ResourceNotFoundException("Merchant onboarding request with id " + merchantOnboardingId + " has not found")
        );
        Account account = merchantOnboarding.getAccount();

        final MerchantOnboardingStatus newStatus = MerchantOnboardingStatus.valueOf(request.getStatus());
        merchantOnboarding.setReviewedAt(LocalDateTime.now());
        merchantOnboarding.setReviewBy(reviewBy);
        merchantOnboarding.setOnboardingStatus(newStatus);
        merchantOnboarding.setReasonReviewed(request.getReason());

        if (newStatus.equals(MerchantOnboardingStatus.ACCEPTED))
            accountServiceContract.accountAddRole(account, RoleNameEnum.ROLE_SELLER);

        return merchantOnboardingMapper.merchantEntityToCompletedResponse(merchantOnboarding);
    }

    private MerchantOnboardingRegisterResponse processMerchantOnboardingRequest(Account account, MerchantOnboardingEssentialRequest request){
        if (merchantOnboardingRepository.existsByAccountAndOnboardingStatus(account, MerchantOnboardingStatus.PENDING))
            throw new BussinessRequirementInvalidException("You cannot register another merchant request while the previous status is PENDING");

        MerchantOnboarding merchantOnboarding = merchantOnboardingMapper.merchantEssentialToEntity(request);
        merchantOnboarding.setRequestedAt(LocalDateTime.now());
        merchantOnboarding.setOnboardingStatus(MerchantOnboardingStatus.PENDING);
        merchantOnboarding.setAccount(account);

        return merchantOnboardingMapper.merchantEntityToRegisterResponse(merchantOnboardingRepository.save(merchantOnboarding));
    }
}
