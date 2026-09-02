package com.andreemeilioc.eunoia_e_comm.accounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Address;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountAddressRepository extends JpaRepository<Address, String>, JpaSpecificationExecutor<Address> {

    @Query(
            """
                    select a from Address a
                    where a.account.id = :accountId and a.isDefault = true"""
    )
    Optional<Address> getDefaultAccountAddressByAccountId(@Param("accountId") String accountId);

    Optional<Address> findFirstByAccountOrderByCreatedAtDesc(Account account);
}
