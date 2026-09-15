package com.andreemeilioc.eunoia_e_comm.shipments.models.entities;

import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import com.andreemeilioc.eunoia_e_comm.shipments.models.enums.ShipmentFeeTypeEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "shipments")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class Shipment extends MetadataBaseEntity {

    @Column(
            nullable = false,
            length = 50
    )
    private String shipmentMethod;
    @Column(
            nullable = false,
            precision = 17,
            scale = 2
    )
    private BigDecimal shipmentFee;
    @Column(
            nullable = false
    )
    @Enumerated(EnumType.STRING)
    private ShipmentFeeTypeEnum shipmentFeeType;
}
