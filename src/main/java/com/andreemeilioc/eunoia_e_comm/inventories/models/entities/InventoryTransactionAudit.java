package com.andreemeilioc.eunoia_e_comm.inventories.models.entities;

import com.andreemeilioc.eunoia_e_comm.inventories.models.enums.InventoryReferenceType;
import com.andreemeilioc.eunoia_e_comm.inventories.models.enums.InventoryTransactionType;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventoryTransactionAudit")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class InventoryTransactionAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Enumerated(EnumType.STRING)
    private InventoryTransactionType transactionType;
    @Enumerated(EnumType.STRING)
    private InventoryReferenceType referenceType;
    private String referenceId;
    private BigDecimal quantity;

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

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;
}
