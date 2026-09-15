package com.andreemeilioc.eunoia_e_comm.orders.models.entities;

import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import com.andreemeilioc.eunoia_e_comm.discounts.models.enums.DiscountValueTypeEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "order_discounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderDiscount extends MetadataBaseEntity {
    @Column(
            nullable = false,
            length = 25
    )
    private String discountName;
    @Column(
            nullable = false
    )
    private Integer discountValue;
    @Enumerated(EnumType.STRING)
    private DiscountValueTypeEnum discountValueType;
    private BigDecimal percentageDiscountMaxAmount;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;
}
