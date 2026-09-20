package com.andreemeilioc.eunoia_e_comm.orders.models.entities;

import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import com.andreemeilioc.eunoia_e_comm.shipments.models.enums.ShipmentFeeTypeEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_shipments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderShipment extends MetadataBaseEntity {
    private LocalDateTime shippedTime;
    @Column(
            nullable = false,
            length = 50
    )
    private String shipmentMethod;
    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal shipmentFee;
    @Enumerated(EnumType.STRING)
    private ShipmentFeeTypeEnum shipmentFeeType;
    @Column(
            nullable = false,
            length = 25
    )
    private String country;
    @Column(
            nullable = false,
            length = 50
    )
    private String province;
    @Column(
            nullable = false,
            length = 50
    )
    private String city;
    @Column(
            nullable = false,
            length = 50
    )
    private String street;
    @Column(
            nullable = false,
            length = 8
    )
    private String postalCode;
    @Column(
            length = 25
    )
    private String alias;
    private Double latitude;
    private Double longitude;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;
}
