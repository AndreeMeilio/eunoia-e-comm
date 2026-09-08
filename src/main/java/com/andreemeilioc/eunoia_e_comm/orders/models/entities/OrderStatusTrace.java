package com.andreemeilioc.eunoia_e_comm.orders.models.entities;

import com.andreemeilioc.eunoia_e_comm.orders.models.enums.OrderStatusEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "order_status_traces")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OrderStatusTrace {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private String id;

    private String traceCode;
    private String notes;
    @Column(
            nullable = false
    )
    @Enumerated(EnumType.STRING)
    private OrderStatusEnum oldStatus;
    @Column(
            nullable = false
    )
    @Enumerated(EnumType.STRING)
    private OrderStatusEnum newStatus;
    private LocalDateTime statusChangeDate;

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

    public OrderStatusTrace(String traceCode, String notes, OrderStatusEnum oldStatus, OrderStatusEnum newStatus, LocalDateTime statusChangeDate, Order order) {
        this.traceCode = traceCode;
        this.notes = notes;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.statusChangeDate = statusChangeDate;
        this.order = order;
    }

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    @OneToMany(mappedBy = "statusTrace", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private Set<OrderStatusTraceDocument> documents = new HashSet<>();
}
