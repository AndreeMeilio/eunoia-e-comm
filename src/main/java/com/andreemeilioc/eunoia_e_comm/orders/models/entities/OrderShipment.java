package com.andreemeilioc.eunoia_e_comm.orders.models.entities;

import com.andreemeilioc.eunoia_e_comm.shipments.models.entities.ShipmentFeeTypeEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_shipments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OrderShipment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private String id;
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

    public OrderShipment(
            LocalDateTime shippedTime,
            String shipmentMethod,
            BigDecimal shipmentFee,
            ShipmentFeeTypeEnum shipmentFeeType,
            String country,
            String province,
            String city,
            String street,
            String postalCode,
            String alias,
            Double latitude,
            Double longitude
    ) {
        this.shippedTime = shippedTime;
        this.shipmentMethod = shipmentMethod;
        this.shipmentFee = shipmentFee;
        this.shipmentFeeType = shipmentFeeType;
        this.country = country;
        this.province = province;
        this.city = city;
        this.street = street;
        this.postalCode = postalCode;
        this.alias = alias;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    @OneToOne
    @JoinColumn(name = "order_id")
    private Order order;
}
