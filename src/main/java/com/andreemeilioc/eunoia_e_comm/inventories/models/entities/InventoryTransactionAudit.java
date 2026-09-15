package com.andreemeilioc.eunoia_e_comm.inventories.models.entities;

import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import com.andreemeilioc.eunoia_e_comm.inventories.models.enums.InventoryReferenceType;
import com.andreemeilioc.eunoia_e_comm.inventories.models.enums.InventoryTransactionType;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "inventoryTransactionAudit")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class InventoryTransactionAudit extends MetadataBaseEntity {

    @Enumerated(EnumType.STRING)
    private InventoryTransactionType transactionType;
    @Enumerated(EnumType.STRING)
    private InventoryReferenceType referenceType;
    private String referenceId;
    private BigDecimal quantity;
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;
}
