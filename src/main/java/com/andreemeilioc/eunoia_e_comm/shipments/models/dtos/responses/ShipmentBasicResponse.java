package com.andreemeilioc.eunoia_e_comm.shipments.models.dtos.responses;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonPropertyOrder({
        "id",
        "shipmentMethod",
        "shipmentFee",
        "shipmentFeeType"
})
public class ShipmentBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String shipmentMethod;
    private BigDecimal shipmentFee;
    private String shipmentFeeType;
}
