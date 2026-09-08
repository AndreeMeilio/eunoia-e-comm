package com.andreemeilioc.eunoia_e_comm.shipments.models.entities;

import com.andreemeilioc.eunoia_e_comm.shipments.models.enums.ShipmentFeeTypeEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "shipments")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Shipment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private String id;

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

    @CreationTimestamp
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(
            name = "updated_at",
            nullable = false
    )
    private LocalDateTime updatedAt;

    public Shipment(String shipmentMethod, BigDecimal shipmentFee, ShipmentFeeTypeEnum shipmentFeeType) {
        this.shipmentMethod = shipmentMethod;
        this.shipmentFee = shipmentFee;
        this.shipmentFeeType = shipmentFeeType;
    }
}
