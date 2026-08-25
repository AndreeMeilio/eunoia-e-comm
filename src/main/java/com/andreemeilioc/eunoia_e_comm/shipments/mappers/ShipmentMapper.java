package com.andreemeilioc.eunoia_e_comm.shipments.mappers;

import com.andreemeilioc.eunoia_e_comm.shipments.models.dtos.requests.ShipmentWritingRequest;
import com.andreemeilioc.eunoia_e_comm.shipments.models.dtos.responses.ShipmentBasicResponse;
import com.andreemeilioc.eunoia_e_comm.shipments.models.entities.Shipment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ShipmentMapper {
    Shipment shipmentWritingRequestToEntity(ShipmentWritingRequest request);

    ShipmentBasicResponse shipmentEntityToBasicResponse(Shipment shipment);
}
