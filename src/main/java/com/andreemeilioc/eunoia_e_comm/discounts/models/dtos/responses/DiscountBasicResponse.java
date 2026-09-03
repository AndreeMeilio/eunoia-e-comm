package com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.DiscountTypeEnum;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.DiscountValueTypeEnum;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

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
    private BigDecimal percentageDiscountMaxAmount;
    private String description;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal minimumPurchase;
    private DiscountTypeEnum type;
    private Boolean isDefault;
    private Set<ProductBasicResponse> allowedProducts;
}
