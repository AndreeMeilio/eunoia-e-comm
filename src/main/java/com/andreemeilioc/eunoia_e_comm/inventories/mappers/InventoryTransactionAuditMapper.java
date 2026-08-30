package com.andreemeilioc.eunoia_e_comm.inventories.mappers;

import com.andreemeilioc.eunoia_e_comm.inventories.models.dtos.responses.InventoryTransactionAuditBasicResponse;
import com.andreemeilioc.eunoia_e_comm.inventories.models.entities.InventoryTransactionAudit;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InventoryTransactionAuditMapper {
    InventoryTransactionAuditBasicResponse inventoryTransactionAuditEntityToBasicResponse(InventoryTransactionAudit inventoryTransactionAudit);
}
