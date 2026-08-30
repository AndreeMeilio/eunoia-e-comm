package com.andreemeilioc.eunoia_e_comm.inventories.models.dtos.requests;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class InventoryTransactionAuditManualRequest {
    @NotEmpty
    private String productId;
    @NotNull
    @Positive
    private BigDecimal quantity;
    @NotEmpty
    @Pattern(regexp = "^(RESTOCK|ADJUSTMENT)$", message = "the value of referenceType manual is either RESTOCK or ADJUSTMENT")
    private String referenceType;
    @NotEmpty
    @Pattern(regexp = "^(ADDITION|SUBTRACTION)$", message = "the value of transactionType manual is either ADDITION or SUBTRACTION")
    private String transactionType;
}
