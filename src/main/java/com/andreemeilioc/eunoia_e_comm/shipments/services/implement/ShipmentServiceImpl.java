package com.andreemeilioc.eunoia_e_comm.shipments.services.implement;

import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.shipments.mappers.ShipmentMapper;
import com.andreemeilioc.eunoia_e_comm.shipments.models.dtos.requests.ShipmentWritingRequest;
import com.andreemeilioc.eunoia_e_comm.shipments.models.dtos.responses.ShipmentBasicResponse;
import com.andreemeilioc.eunoia_e_comm.shipments.models.entities.Shipment;
import com.andreemeilioc.eunoia_e_comm.shipments.models.entities.ShipmentFeeTypeEnum;
import com.andreemeilioc.eunoia_e_comm.shipments.repositories.ShipmentRepository;
import com.andreemeilioc.eunoia_e_comm.shipments.services.contract.ShipmentServiceContract;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ShipmentServiceImpl implements ShipmentServiceContract {

    @Autowired
    private ShipmentRepository shipmentRepository;
    @Autowired
    private ShipmentMapper shipmentMapper;

    @Override
    public Page<ShipmentBasicResponse> getAllShipment(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    ) {
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        final Page<Shipment> shipments = shipmentRepository.findAll(pageable);

        return shipments.map(shipment -> shipmentMapper.shipmentEntityToBasicResponse(shipment));
    }

    @Override
    public ShipmentBasicResponse detailShipment(String shipmentId) {
        return shipmentMapper.shipmentEntityToBasicResponse(
                shipmentRepository.findById(shipmentId).orElseThrow(
                        () -> new ResourceNotFoundException("Shipment with id " + shipmentId + " has not been found")
                )
        );
    }

    @Override
    public ShipmentBasicResponse createShipment(ShipmentWritingRequest request) {
        return shipmentMapper.shipmentEntityToBasicResponse(
                shipmentRepository.save(
                        shipmentMapper.shipmentWritingRequestToEntity(request)
                )
        );
    }

    @Transactional
    @Override
    public ShipmentBasicResponse updateShipment(ShipmentWritingRequest request, String shipmentId) {
        Shipment shipment = shipmentRepository.findById(shipmentId).orElseThrow(
                () -> new ResourceNotFoundException("Shipment with id " + shipmentId + " has not been found")
        );
        shipment.setShipmentMethod(request.getShipmentMethod());
        shipment.setShipmentFee(request.getShipmentFee());
        shipment.setShipmentFeeType(ShipmentFeeTypeEnum.valueOf(request.getShipmentFeeType()));

        return shipmentMapper.shipmentEntityToBasicResponse(shipment);
    }
}
