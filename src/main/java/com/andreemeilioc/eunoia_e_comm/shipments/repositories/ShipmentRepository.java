package com.andreemeilioc.eunoia_e_comm.shipments.repositories;

import com.andreemeilioc.eunoia_e_comm.shipments.models.entities.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, String> {
}
