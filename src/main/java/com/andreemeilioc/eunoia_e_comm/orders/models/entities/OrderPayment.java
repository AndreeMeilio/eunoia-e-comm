package com.andreemeilioc.eunoia_e_comm.orders.models.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OrderPayment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private String id;

    private Integer attemptCounter;
    @Column(
            nullable = false
    )
    @Enumerated(EnumType.STRING)

    private OrderPaymentMethodEnum paymentMethod;
    @Column(
            nullable = false
    )
    @Enumerated(EnumType.STRING)

    private OrderPaymentStatusEnum paymentStatus;
    private LocalDateTime paymentExpired;
    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal paymentAmount;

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
    private LocalDateTime updateAt;

    public OrderPayment(
            Integer attemptCounter,
            OrderPaymentMethodEnum paymentMethod,
            OrderPaymentStatusEnum paymentStatus,
            LocalDateTime paymentExpired,
            BigDecimal paymentAmount
    ) {
        this.attemptCounter = attemptCounter;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.paymentExpired = paymentExpired;
        this.paymentAmount = paymentAmount;
    }

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;
}
