package com.andreemeilioc.eunoia_e_comm.orders.models.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "order_status_trace_documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OrderStatusTraceDocument {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private String id;
    private String document;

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

    public OrderStatusTraceDocument(String document, OrderStatusTrace statusTrace) {
        this.document = document;
        this.statusTrace = statusTrace;
    }

    @ManyToOne
    @JoinColumn(name = "order_status_trace_id")
    private OrderStatusTrace statusTrace;
}
