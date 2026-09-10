package com.andreemeilioc.eunoia_e_comm.accounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountAddressRepository extends JpaRepository<Address, String>, JpaSpecificationExecutor<Address> {

    Optional<Address> findByAccountAndIsDefaultTrue(Account account);
    Optional<Address> findFirstByAccountOrderByCreatedAtDesc(Account account);

    boolean existsByIdAndAccountId(String addressId, String accountId);
}
