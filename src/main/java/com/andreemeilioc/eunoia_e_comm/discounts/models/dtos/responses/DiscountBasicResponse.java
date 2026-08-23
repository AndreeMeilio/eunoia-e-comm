package com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.DiscountTypeEnum;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.DiscountValueTypeEnum;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonPropertyOrder({
        "id",
        "discountName",
        "discountValue",
        "discountValueType",
        "description",
        "startDate",
        "endDate",
        "minimumPurchase",
        "type"
})
public class DiscountBasicResponse {
    @EqualsAndHashCode.Include
    private String id;
    private String discountName;
    private Integer discountValue;
    private DiscountValueTypeEnum discountValueType;
    private String description;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal minimumPurchase;
    private DiscountTypeEnum type;
}
