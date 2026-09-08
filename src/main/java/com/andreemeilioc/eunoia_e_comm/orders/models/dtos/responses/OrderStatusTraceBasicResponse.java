package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.orders.models.enums.OrderStatusEnum;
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
