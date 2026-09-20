package com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests;

import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderProductAndDiscountProductAvailabilityChecker;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductQuantityWritingRequest implements OrderProductAndDiscountProductAvailabilityChecker {
    @NotEmpty
    private String productId;
    @NotNull
    @DecimalMin("1.0")
    private BigDecimal quantity;
    private String discountId;

    @Override
    public String getProductIdChecker() {
        return productId;
    }

    @Override
    public String getDiscountIdChecker() {
        return discountId;
    }

    @Override
    public BigDecimal getQuantityChecker() {
        return quantity;
    }
}
