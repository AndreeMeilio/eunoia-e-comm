package com.andreemeilioc.eunoia_e_comm.inventories.controllers;

import com.andreemeilioc.eunoia_e_comm.core.requests.PageParam;
import com.andreemeilioc.eunoia_e_comm.core.requests.PageParamRequest;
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
            @PageParam(defaultSortBy = "createdAt", defaultSortOrder = "desc") PageParamRequest param,
            @RequestParam(name = "productId", required = false) String productId,
            @RequestParam(name = "referenceType", required = false) String referenceType,
            @RequestParam(name = "transactionType", required = false) String transactionType,
            @RequestParam(name = "referenceId", required = false) String referenceId
    ){
        return ResponseUtils.pageResponse(
                inventoryTransactionAuditServiceContract.getAllDiscount(
                        param.getPage(), param.getSize(), param.getSortBy(), param.getSortOrder(), productId, referenceType, transactionType, referenceId
                ),
                "The inventory transaction audit request has been successfully"
        );
    }

    @PostMapping("/{productId}")
    public ResponseEntity<GenericRestApiResponse<InventoryTransactionAuditBasicResponse>> addManualInventoryAudit(
            @PathVariable(name = "productId") String productId,
            @Valid @RequestBody InventoryTransactionAuditManualRequest request
    ){
        return ResponseUtils.createdGenericResponse(
                inventoryTransactionAuditServiceContract.manualInventoryAudit(productId, request),
                "The manual inventory audit has been successfully"
        );
    }

}
