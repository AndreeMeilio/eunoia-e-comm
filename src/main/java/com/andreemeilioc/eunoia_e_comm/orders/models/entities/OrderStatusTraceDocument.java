package com.andreemeilioc.eunoia_e_comm.orders.models.entities;

import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "order_status_trace_documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusTraceDocument extends MetadataBaseEntity {
    private String document;

    @ManyToOne
    @JoinColumn(name = "order_status_trace_id")
    private OrderStatusTrace statusTrace;
}
