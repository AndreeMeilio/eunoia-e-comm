package com.andreemeilioc.eunoia_e_comm.inventories.repositories;

import com.andreemeilioc.eunoia_e_comm.inventories.models.entities.InventoryTransactionAudit;
import com.andreemeilioc.eunoia_e_comm.inventories.models.enums.InventoryReferenceType;
import com.andreemeilioc.eunoia_e_comm.inventories.models.enums.InventoryTransactionType;
import org.springframework.data.jpa.domain.Specification;

public class InventoryTransactionAuditSpecification {
    public static Specification<InventoryTransactionAudit> inventoryTransactionAuditEqualProductId(String productId){
        return (root, query, criteriaBuilder) -> {
            if (productId == null || productId.isEmpty()) return null;

            return criteriaBuilder.equal(
                    root.get("product").get("id"),
                    productId
            );
        };
    }

    public static Specification<InventoryTransactionAudit> inventoryTransactionAuditEqualReferenceType(InventoryReferenceType referenceType){
        return (root, query, criteriaBuilder) -> {
            if (referenceType == null) return null;

            return criteriaBuilder.equal(
                    root.get("referenceType"),
                    referenceType
            );
        };
    }

    public static Specification<InventoryTransactionAudit> inventoryTransactionAuditEqualTransactionType(InventoryTransactionType transactionType){
        return (root, query, criteriaBuilder) -> {
            if (transactionType == null) return null;

            return criteriaBuilder.equal(
                    root.get("transactionType"),
                    transactionType
            );
        };
    }

    public static Specification<InventoryTransactionAudit> inventoryTransactionAuditEqualReferenceId(String referenceId){
        return (root, query, criteriaBuilder) -> {
            if (referenceId == null || referenceId.isEmpty()) return null;

            return criteriaBuilder.equal(
                    root.get("referenceId"),
                    referenceId
            );
        };
    }
}
