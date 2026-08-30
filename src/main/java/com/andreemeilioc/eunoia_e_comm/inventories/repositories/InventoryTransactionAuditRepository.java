package com.andreemeilioc.eunoia_e_comm.inventories.repositories;

import com.andreemeilioc.eunoia_e_comm.inventories.models.entities.InventoryTransactionAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryTransactionAuditRepository extends JpaRepository<InventoryTransactionAudit, String>, JpaSpecificationExecutor<InventoryTransactionAudit> {
}
