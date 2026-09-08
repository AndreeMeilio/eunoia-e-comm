package com.andreemeilioc.eunoia_e_comm.orders.models.entities;

import com.andreemeilioc.eunoia_e_comm.orders.models.enums.OrderPaymentStatusEnum;
import com.andreemeilioc.eunoia_e_comm.payments.models.enums.PaymentFeeTypeEnum;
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
            nullable = false,
            length = 50
    )
    private String paymentMethod;
    @Column(
            nullable = false,
            precision = 17,
            scale = 2
    )
    private BigDecimal paymentFee;
    @Column(
            nullable = false
    )
    @Enumerated(EnumType.STRING)
    private PaymentFeeTypeEnum paymentFeeType;
    @Column(
            nullable = false
    )
    @Enumerated(EnumType.STRING)

    private OrderPaymentStatusEnum paymentStatus;
    private LocalDateTime paymentExpired;
    private LocalDateTime paymentDate;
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
    private LocalDateTime updatedAt;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    public OrderPayment(
            Integer attemptCounter,
            String paymentMethod,
            BigDecimal paymentFee,
            PaymentFeeTypeEnum paymentFeeType,
            OrderPaymentStatusEnum paymentStatus,
            LocalDateTime paymentExpired,
            BigDecimal paymentAmount,
            Order order
    ) {
        this.attemptCounter = attemptCounter;
        this.paymentMethod = paymentMethod;
        this.paymentFee = paymentFee;
        this.paymentFeeType = paymentFeeType;
        this.paymentStatus = paymentStatus;
        this.paymentExpired = paymentExpired;
        this.paymentAmount = paymentAmount;
        this.order = order;
    }
}
