package com.andreemeilioc.eunoia_e_comm.inventories.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.inventories.models.enums.InventoryReferenceType;
import com.andreemeilioc.eunoia_e_comm.inventories.models.enums.InventoryTransactionType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
