package com.andreemeilioc.eunoia_e_comm.shipments.controllers;

import com.andreemeilioc.eunoia_e_comm.core.requests.PageParam;
import com.andreemeilioc.eunoia_e_comm.core.requests.PageParamRequest;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericPageRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.responses.GenericRestApiResponse;
import com.andreemeilioc.eunoia_e_comm.core.utils.ResponseUtils;
import com.andreemeilioc.eunoia_e_comm.shipments.models.dtos.requests.ShipmentWritingRequest;
import com.andreemeilioc.eunoia_e_comm.shipments.models.dtos.responses.ShipmentBasicResponse;
import com.andreemeilioc.eunoia_e_comm.shipments.services.contract.ShipmentServiceContract;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shipments")
public class ShipmentController {

    @Autowired
    private ShipmentServiceContract shipmentServiceContract;

    @GetMapping
    public ResponseEntity<GenericPageRestApiResponse<List<ShipmentBasicResponse>>> getAllShipments(
            @PageParam(defaultSortBy = "shipmentMethod") PageParamRequest param
    ){
        return ResponseUtils.pageResponse(
                shipmentServiceContract.getAllShipment(
                        param.getPage(),
                        param.getSize(),
                        param.getSortBy(),
                        param.getSortOrder()
                ),
                "The shipments request has been successfully"
        );
    }

    @GetMapping("/{shipmentId}")
    public ResponseEntity<GenericRestApiResponse<ShipmentBasicResponse>> getDetailShipment(
            @PathVariable(name = "shipmentId") String shipmentId
    ){
        return ResponseUtils.okGenericResponse(
                shipmentServiceContract.detailShipment(shipmentId),
                "The shipment request has been successfully"
        );
    }

    @PostMapping
    public ResponseEntity<GenericRestApiResponse<ShipmentBasicResponse>> createShipment(
            @Valid @RequestBody ShipmentWritingRequest request
    ){
        return ResponseUtils.createdGenericResponse(
                shipmentServiceContract.createShipment(request),
                "The shipment creation has been successfully"
        );
    }

    @PutMapping("/{shipmentId}")
    public ResponseEntity<GenericRestApiResponse<ShipmentBasicResponse>> updateShipment(
            @Valid @RequestBody ShipmentWritingRequest request,
            @PathVariable(name = "shipmentId") String shipmentId
    ){
        return ResponseUtils.okGenericResponse(
                shipmentServiceContract.updateShipment(request, shipmentId),
                "The shipment update has been successfully"
        );
    }

}
