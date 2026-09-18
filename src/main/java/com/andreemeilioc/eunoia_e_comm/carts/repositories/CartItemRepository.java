package com.andreemeilioc.eunoia_e_comm.carts.repositories;

import com.andreemeilioc.eunoia_e_comm.carts.models.entities.Cart;
import com.andreemeilioc.eunoia_e_comm.carts.models.entities.CartItem;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, String> {
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);

    @Transactional
    @Modifying
    @Query("delete from CartItem ci where ci.product = :product")
    void deleteCartItemWithSpecificProduct(Product product);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from CartItem ci where ci.cart = :cart")
    void deleteAllByCart(@Param("cart") Cart cart);

    @Query("""
        select ci
        from CartItem ci
        join fetch ci.product p
        left join fetch p.images pi
        left join fetch ci.discount d
        where ci.cart = :cart
    """)
    Set<CartItem> getCartItemsWithProductAndDiscountByCart(@Param("cart") Cart cart);
}
