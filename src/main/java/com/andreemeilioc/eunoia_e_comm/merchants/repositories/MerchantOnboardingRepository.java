package com.andreemeilioc.eunoia_e_comm.merchants.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.merchants.models.entities.MerchantOnboarding;
import com.andreemeilioc.eunoia_e_comm.merchants.models.enums.MerchantOnboardingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MerchantOnboardingRepository extends JpaRepository<MerchantOnboarding, String> {
    boolean existsByAccountAndOnboardingStatus(Account account, MerchantOnboardingStatus onboardingStatus);
    Optional<MerchantOnboarding> findFirstByAccountOrderByRequestedAtDesc(Account account);
}
