package com.andreemeilioc.eunoia_e_comm.inventories.controllers;

import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import com.andreemeilioc.eunoia_e_comm.inventories.models.dtos.requests.InventoryTransactionAuditManualRequest;
import com.andreemeilioc.eunoia_e_comm.inventories.models.dtos.responses.InventoryTransactionAuditBasicResponse;
import com.andreemeilioc.eunoia_e_comm.inventories.services.contract.InventoryTransactionAuditServiceContract;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory-audits")
public class InventoryTransactionAuditController {

    @Autowired
    private InventoryTransactionAuditServiceContract inventoryTransactionAuditServiceContract;

    @GetMapping
    public ResponseEntity<GenericPageRestApiResponse<List<InventoryTransactionAuditBasicResponse>>> getAllInventoryAudit(
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(name = "sortBy", required = false, defaultValue = "createdAt") String sortBy,
            @RequestParam(name = "sortOrder", required = false, defaultValue = "desc") String sortOrder,
            @RequestParam(name = "productId", required = false) String productId,
            @RequestParam(name = "referenceType", required = false) String referenceType,
            @RequestParam(name = "transactionType", required = false) String transactionType,
            @RequestParam(name = "referenceId", required = false) String referenceId
    ){
        return ResponseUtils.pageResponse(
                inventoryTransactionAuditServiceContract.getAllDiscount(
                        page, size, sortBy, sortOrder, productId, referenceType, transactionType, referenceId
                ),
                "The inventory transaction audit request has been successfully",
                page,
                size,
                sortBy,
                sortOrder
        );
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<InventoryTransactionAuditBasicResponse>> addManualInventoryAudit(@Valid @RequestBody InventoryTransactionAuditManualRequest request){
        return ResponseUtils.createdGenericResponse(
                inventoryTransactionAuditServiceContract.manualInventoryAudit(request),
                "The manual inventory audit has been successfully"
        );
    }

}
