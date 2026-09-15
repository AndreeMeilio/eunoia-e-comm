package com.andreemeilioc.eunoia_e_comm.orders.models.entities;

import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import com.andreemeilioc.eunoia_e_comm.discounts.models.enums.DiscountValueTypeEnum;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem extends MetadataBaseEntity {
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

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;
}
