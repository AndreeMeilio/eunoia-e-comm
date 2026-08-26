package com.andreemeilioc.eunoia_e_comm.discounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DiscountRepository extends JpaRepository<Discount, String> {
    Page<Discount> findAllBySeller(Pageable pageable, Account account);

    Optional<Discount> findBySellerAndIsDefault(Account account, Boolean isDefault);

}
