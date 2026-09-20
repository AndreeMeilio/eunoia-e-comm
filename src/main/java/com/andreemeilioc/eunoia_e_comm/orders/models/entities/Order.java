package com.andreemeilioc.eunoia_e_comm.orders.models.entities;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import com.andreemeilioc.eunoia_e_comm.orders.models.enums.OrderStatusEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Order extends MetadataBaseEntity {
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

    public Order(
            LocalDateTime orderTime,
            BigDecimal totalPriceBeforeDiscount,
            BigDecimal totalPriceAfterDiscount,
            OrderStatusEnum orderStatus,
            Account account
    ) {
        this.orderTime = orderTime;
        this.totalPriceBeforeDiscount = totalPriceBeforeDiscount;
        this.totalPriceAfterDiscount = totalPriceAfterDiscount;
        this.orderStatus = orderStatus;
        this.account = account;
    }

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;

    @OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST, orphanRemoval = true)
    private Set<OrderPayment> orderPayments = new HashSet<>();

    @OneToOne(mappedBy = "order", cascade = CascadeType.PERSIST, orphanRemoval = true)
    private OrderShipment orderShipment;

    @OneToMany(mappedBy = "order", orphanRemoval = true, cascade = CascadeType.PERSIST)
    private List<OrderDiscount> orderDiscounts = new ArrayList<>();

    @OneToMany(mappedBy = "order", orphanRemoval = true)
    private Set<OrderStatusTrace> statusTraces = new HashSet<>();
}
