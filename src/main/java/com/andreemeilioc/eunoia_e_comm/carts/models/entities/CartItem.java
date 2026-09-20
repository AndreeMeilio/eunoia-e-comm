package com.andreemeilioc.eunoia_e_comm.carts.models.entities;

import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderProductAndDiscountProductAvailabilityChecker;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "cart_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartItem extends MetadataBaseEntity implements OrderProductAndDiscountProductAvailabilityChecker {
    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal quantity;

    public CartItem(Product product, BigDecimal quantity, Cart cart, Discount discount) {
        this.product = product;
        this.quantity = quantity;
        this.cart = cart;
        this.discount = discount;
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "discount_id")
    private Discount discount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id")
    private Cart cart;

    @Override
    public String getProductIdChecker() {
        return product.getId();
    }

    @Override
    public String getDiscountIdChecker() {
        return discount != null ? discount.getId() : null;
    }

    @Override
    public BigDecimal getQuantityChecker() {
        return quantity;
    }
}
