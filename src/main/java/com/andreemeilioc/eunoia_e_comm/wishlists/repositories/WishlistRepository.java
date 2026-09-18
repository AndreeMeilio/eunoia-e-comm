package com.andreemeilioc.eunoia_e_comm.wishlists.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.wishlists.models.entities.Wishlist;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, String>{
    @Modifying
    @Transactional
    void deleteByAccountAndProduct(Account account, Product product);

    @Modifying
    @Transactional
    @Query("""
        delete from Wishlist wl
        where wl.product = :product
    """)
    void deleteByProduct(@Param("product") Product product);

    @Query("""
        select wl from Wishlist wl
        left join fetch wl.product wlp
        left join fetch wlp.images wlpi
        where wl.account = :account
    """)
    Set<Wishlist> findAllByAccountQuery(@Param("account") Account account);
}
