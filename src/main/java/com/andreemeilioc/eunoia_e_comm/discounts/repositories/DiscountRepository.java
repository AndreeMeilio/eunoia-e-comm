package com.andreemeilioc.eunoia_e_comm.discounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import com.andreemeilioc.eunoia_e_comm.discounts.models.enums.DiscountTypeEnum;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface DiscountRepository extends JpaRepository<Discount, String>, JpaSpecificationExecutor<Discount> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Override
    Optional<Discount> findById(String s);

    Optional<Discount> findBySellerAndIsDefaultAndType(Account account, Boolean isDefault, DiscountTypeEnum type);
    boolean existsBySellerAndType(Account seller, DiscountTypeEnum type);
    Discount findBySellerAndIsDefaultAndTypeAndAllowedProductsContains(Account account, Boolean isDefault, DiscountTypeEnum type, Product product);

    @Modifying
    @Query("update CartItem ci set ci.discount = null where ci.discount = :discount")
    void updateDiscountToNull(@Param("discount") Discount discount);
    boolean existsByIdAndAllowedProductsContains(String discountId, Product product);

    @Query("""
        select d from Discount d
        where d.id in :discountIds and d.type = 'TRANSACTION'
        order by d.discountValueType desc, d.percentageDiscountMaxAmount asc
    """)
    List<Discount> getDiscountTransactions(@Param("discountIds") Set<String> discountIds);
    boolean existsByIdAndSellerId(String discountId, String sellerId);

    @Query("""
        select di from Discount di
        left join fetch di.allowedProducts
        where di.id = :id
    """)
    Optional<Discount> findByIdWithProductAllowed(@Param("id") String discountId);
}
