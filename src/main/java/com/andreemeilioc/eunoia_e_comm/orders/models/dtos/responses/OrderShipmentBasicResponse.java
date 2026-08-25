package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.shipments.models.entities.ShipmentFeeTypeEnum;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonPropertyOrder({
        "id",
        "shippedTime",
        "shipmentMethod",
        "shipmentFee",
        "shipmentFeeType",
        "country",
        "province",
        "city",
        "street",
        "postalCode",
        "alias",
        "latitude",
        "longitude"
})
public class OrderShipmentBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private LocalDateTime shippedTime;
    private String shipmentMethod;
    private BigDecimal shipmentFee;
    private ShipmentFeeTypeEnum shipmentFeeType;
    private String country;
    private String province;
    private String city;
    private String street;
    private String postalCode;
    private String alias;
    private Double latitude;
    private Double longitude;
}
