package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OrderCancelationResponse extends OrderBasicResponse{
    private LocalDateTime statusChangeDate;
    private String reason;

}
