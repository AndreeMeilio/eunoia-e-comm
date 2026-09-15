package com.andreemeilioc.eunoia_e_comm.orders.models.entities;

import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import com.andreemeilioc.eunoia_e_comm.orders.models.enums.OrderPaymentStatusEnum;
import com.andreemeilioc.eunoia_e_comm.payments.models.enums.PaymentFeeTypeEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderPayment extends MetadataBaseEntity {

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
