package com.andreemeilioc.eunoia_e_comm.discounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.DiscountTypeEnum;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.DiscountValueTypeEnum;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface DiscountRepository extends JpaRepository<Discount, String> {
    Page<Discount> findAllBySeller(Pageable pageable, Account account);
    Page<Discount> findAllBySellerAndType(Pageable pageable, Account seller, DiscountTypeEnum discountType);
    Optional<Discount> findBySellerAndIsDefaultAndType(Account account, Boolean isDefault, DiscountTypeEnum type);
    Set<Discount> findAllByIdInOrderByTypeDesc(Set<String> ids);
    boolean existsBySellerAndType(Account seller, DiscountTypeEnum type);

    Discount findBySellerAndIsDefaultAndTypeAndAllowedProductsContains(Account account, Boolean isDefault, DiscountTypeEnum type, Product product);

    @Modifying
    @Query("update CartItem ci set ci.discount = null where ci.discount = :discount")
    int updateDiscountToNull(@Param("discount") Discount discount);

    boolean existsByIdAndAllowedProductsContains(String discountId, Product product);

    @Query("""
            select d from Discount d
            where d.id in :discountIds and d.type = 'TRANSACTION'
            order by d.discountValueType desc, d.percentageDiscountMaxAmount asc""")
    List<Discount> getDiscountTransactions(@Param("discountIds") Set<String> discountIds);
}
