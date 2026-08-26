package com.andreemeilioc.eunoia_e_comm.discounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.DiscountTypeEnum;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.DiscountValueTypeEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface DiscountRepository extends JpaRepository<Discount, String> {
    Page<Discount> findAllBySeller(Pageable pageable, Account account);

    Page<Discount> findAllBySellerAndType(Pageable pageable, Account seller, DiscountTypeEnum discountType);

    Optional<Discount> findBySellerAndIsDefault(Account account, Boolean isDefault);

    Set<Discount> findAllByIdInOrderByTypeDesc(Set<String> ids);

}
