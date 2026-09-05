package com.andreemeilioc.eunoia_e_comm.orders.models.entities;

import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.DiscountValueTypeEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private String id;

    @Column(
            nullable = false
    )
    @EqualsAndHashCode.Include
    private String productId;
    @Column(
            nullable = false,
            length = 25
    )
    private String productName;
    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal productUnitPriceBeforeDiscount;
    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal productUnitPriceAfterDiscount;
    @Column(
            length = 25
    )
    private String discountName;
    private Integer discountValue;
    @Enumerated(EnumType.STRING)
    private DiscountValueTypeEnum discountValueType;
    private BigDecimal percentageDiscountMaxAmount;
    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal quantity;
    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal totalPrice;

    @CreationTimestamp
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(
            name = "updated_at",
            nullable = false
    )
    private LocalDateTime updatedAt;

    public OrderItem(
            String productId,
            String productName,
            BigDecimal productUnitPriceBeforeDiscount,
            BigDecimal productUnitPriceAfterDiscount,
            String discountName,
            Integer discountValue,
            BigDecimal quantity,
            BigDecimal totalPrice
    ) {
        this.productId = productId;
        this.productName = productName;
        this.productUnitPriceBeforeDiscount = productUnitPriceBeforeDiscount;
        this.productUnitPriceAfterDiscount = productUnitPriceAfterDiscount;
        this.discountName = discountName;
        this.discountValue = discountValue;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
    }

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;
}
