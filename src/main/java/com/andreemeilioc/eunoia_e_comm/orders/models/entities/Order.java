package com.andreemeilioc.eunoia_e_comm.orders.models.entities;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private String id;
    @Column(
            columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
    )
    private LocalDateTime orderTime;
    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal totalPriceBeforeDiscount;
    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal totalPriceAfterDiscount;
    @Enumerated(EnumType.STRING)

    private OrderStatusEnum orderStatus;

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

    public Order(
            LocalDateTime orderTime,
            BigDecimal totalPriceBeforeDiscount,
            BigDecimal totalPriceAfterDiscount,
            OrderStatusEnum orderStatus
    ) {
        this.orderTime = orderTime;
        this.totalPriceBeforeDiscount = totalPriceBeforeDiscount;
        this.totalPriceAfterDiscount = totalPriceAfterDiscount;
        this.orderStatus = orderStatus;
    }

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;

    @OneToMany(mappedBy = "order", orphanRemoval = true)
    private Set<OrderItem> orderItems;

    @OneToMany(mappedBy = "order")
    private Set<OrderPayment> orderPayments;

    @OneToOne(mappedBy = "order", orphanRemoval = true)
    private OrderShipment orderShipment;

    @OneToMany(mappedBy = "order", orphanRemoval = true)
    private Set<OrderDiscount> orderDiscounts;
}
