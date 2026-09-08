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
import org.springframework.stereotype.Repository;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, String>{
    @Modifying
    @Transactional
    void deleteByAccountAndProduct(Account account, Product product);
    @Modifying
    @Transactional
    void deleteByProduct(Product product);
    Page<Wishlist> findAllByAccount(Pageable pageable, Account account);
}
