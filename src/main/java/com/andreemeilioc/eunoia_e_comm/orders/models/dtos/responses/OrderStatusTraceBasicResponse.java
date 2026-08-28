package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderStatusEnum;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OrderStatusTraceBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String traceCode;
    private String notes;
    private OrderStatusEnum oldStatus;
    private OrderStatusEnum newStatus;
    private LocalDateTime statusChangeDate;
}
