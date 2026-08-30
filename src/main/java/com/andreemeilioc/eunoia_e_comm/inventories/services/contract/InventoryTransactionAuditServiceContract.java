package com.andreemeilioc.eunoia_e_comm.inventories.services.contract;

import com.andreemeilioc.eunoia_e_comm.inventories.models.dtos.requests.InventoryTransactionAuditManualRequest;
import com.andreemeilioc.eunoia_e_comm.inventories.models.dtos.responses.InventoryTransactionAuditBasicResponse;
import com.andreemeilioc.eunoia_e_comm.inventories.models.entities.InventoryTransactionAudit;
import com.andreemeilioc.eunoia_e_comm.inventories.models.enums.InventoryReferenceType;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;

import java.math.BigDecimal;

public interface InventoryTransactionAuditServiceContract {
    InventoryTransactionAuditBasicResponse additionOrderInventoryAudit(Product product, InventoryReferenceType referenceType, String referenceId, BigDecimal quantity);
    InventoryTransactionAuditBasicResponse subtractionOrderInventoryAudit(Product product, InventoryReferenceType referenceType, String referenceId, BigDecimal quantity);

    InventoryTransactionAuditBasicResponse additionManualInventoryAudit(Product product, InventoryReferenceType referenceType, String referenceId, BigDecimal quantity);
    InventoryTransactionAuditBasicResponse subtractionManualInventoryAudit(Product product, InventoryReferenceType referenceType, String referenceId, BigDecimal quantity);

    InventoryTransactionAuditBasicResponse manualInventoryAudit(InventoryTransactionAuditManualRequest request);
}
