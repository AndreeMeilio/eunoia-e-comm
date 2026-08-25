package com.andreemeilioc.eunoia_e_comm.shipments.services.contract;

import com.andreemeilioc.eunoia_e_comm.shipments.models.dtos.requests.ShipmentWritingRequest;
import com.andreemeilioc.eunoia_e_comm.shipments.models.dtos.responses.ShipmentBasicResponse;
import org.springframework.data.domain.Page;

public interface ShipmentServiceContract {
    Page<ShipmentBasicResponse> getAllShipment(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    );
    ShipmentBasicResponse detailShipment(String shipmentId);
    ShipmentBasicResponse createShipment(ShipmentWritingRequest request);

    ShipmentBasicResponse updateShipment(ShipmentWritingRequest request, String shipmentId);
}
