package com.andreemeilioc.eunoia_e_comm.accounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Address;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountAddressRepository extends JpaRepository<Address, String>, JpaSpecificationExecutor<Address> {

    Page<Address> findAllByAccount(Pageable pageable, Account account);
    Optional<Address> findByAccountAndIsDefaultTrue(Account account);
    Optional<Address> findFirstByAccountOrderByCreatedAtDesc(Account account);

    boolean existsByIdAndAccountId(String addressId, String accountId);
    boolean existsByAccount(Account account);

    @Modifying(clearAutomatically = true)
    @Query("""
        update Address a
        set a.isDefault = false
        where a.account = :account
        and a.isDefault = true
    """)
    void unsetAddressAccountDefault(@Param("account") Account account);
}
