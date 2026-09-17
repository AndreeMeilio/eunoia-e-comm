package com.andreemeilioc.eunoia_e_comm.merchants.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.merchants.models.entities.MerchantOnboarding;
import com.andreemeilioc.eunoia_e_comm.merchants.models.enums.MerchantOnboardingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface MerchantOnboardingRepository extends JpaRepository<MerchantOnboarding, String> {
    boolean existsByAccountAndOnboardingStatus(Account account, MerchantOnboardingStatus onboardingStatus);
    Optional<MerchantOnboarding> findFirstByAccountOrderByRequestedAtDesc(Account account);

    @Query("""
        select mo from MerchantOnboarding mo
        left join fetch mo.account moa
        left join fetch mo.reviewBy mor
        join fetch moa.accountProfile moaa
        join fetch mor.accountProfile mora
        where mo.id = :id
    """)
    Optional<MerchantOnboarding> findByIdCompletedWithCreatedByAndReviewBy(@Param("id") String merchantOnboardingId);

    @Query("""
        select mo from MerchantOnboarding mo
        left join fetch mo.account moa
        left join fetch mo.reviewBy mor
        join fetch moa.accountProfile moaa
        left join fetch mor.accountProfile mora
        where mo.account = :account
        order by mo.requestedAt desc
    """)
    Set<MerchantOnboarding> findByIdCompletedWithCreatedByAndReviewByAccount(@Param("account") Account account);

}
