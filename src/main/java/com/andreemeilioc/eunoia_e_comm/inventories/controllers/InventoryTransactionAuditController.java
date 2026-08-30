package com.andreemeilioc.eunoia_e_comm.inventories.controllers;

import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import com.andreemeilioc.eunoia_e_comm.inventories.models.dtos.requests.InventoryTransactionAuditManualRequest;
import com.andreemeilioc.eunoia_e_comm.inventories.models.dtos.responses.InventoryTransactionAuditBasicResponse;
import com.andreemeilioc.eunoia_e_comm.inventories.services.contract.InventoryTransactionAuditServiceContract;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory-audits")
public class InventoryTransactionAuditController {

    @Autowired
    private InventoryTransactionAuditServiceContract inventoryTransactionAuditServiceContract;

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<InventoryTransactionAuditBasicResponse>> addManualInventoryAudit(@Valid @RequestBody InventoryTransactionAuditManualRequest request){
        return ResponseUtils.createdGenericResponse(
                inventoryTransactionAuditServiceContract.manualInventoryAudit(request),
                "The manual inventory audit has been successfully"
        );
    }

}
