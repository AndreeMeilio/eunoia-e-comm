package com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.requests;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class DiscountWritingRequest {
    @NotEmpty
    @Size(max = 25, message = "maximum character is up to 25")
    private String discountName;
    @PositiveOrZero
    private Integer discountValue;
    @NotEmpty
    @Pattern(regexp = "^(PERCENTAGE|FIXED)$", message = "the value of discountValueType is either PERCENTAGE or FIXED")
    private String discountValueType;
    private String description;
    private BigDecimal percentageDiscountMaxAmount;
    @NotNull
    private LocalDateTime startDate;
    @Future
    private LocalDateTime endDate;
    @PositiveOrZero
    private BigDecimal minimumPurchase;
    @NotEmpty
    @Pattern(regexp = "^(PRODUCT|TRANSACTION)$", message = "the value of type is either PRODUCT or TRANSACTION")
    private String type;
    private Boolean isDefault;
    private DiscountProductAddedRequest productsAdded;
}

