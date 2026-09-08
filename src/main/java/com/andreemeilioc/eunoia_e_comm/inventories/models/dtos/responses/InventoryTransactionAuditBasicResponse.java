package com.andreemeilioc.eunoia_e_comm.inventories.models.dtos.responses;

import lombok.*;

import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class InventoryTransactionAuditBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String transactionType;
    private String referenceType;
    private String referenceId;
    private BigDecimal quantity;
}
