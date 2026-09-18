package com.andreemeilioc.eunoia_e_comm.products.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.carts.models.entities.CartItem;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Category;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface ProductRepository extends JpaRepository<Product, String>, JpaSpecificationExecutor<Product> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Override
    Optional<Product> findById(String s);

    Set<Product> findAllBySeller(Account seller);
    Set<Product> findAllBySellerAndIdIn(Account seller, List<String> productIds);
    Set<Product> findAllBySellerAndIdNotIn(Account seller, List<String> productIds);
    boolean existsByCategory(Category category);
    boolean existsByIdAndSellerId(String productId, String sellerId);

    @Query("""
        select p from Product p
        left join fetch p.images pi
        where p.id = :id
    """)
    Optional<Product> getDetailById(@Param("id") String productId);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        delete from Product p
        where p.id = :id
    """)
    void deleteBulkProduct(@Param("id") String productId);
}
