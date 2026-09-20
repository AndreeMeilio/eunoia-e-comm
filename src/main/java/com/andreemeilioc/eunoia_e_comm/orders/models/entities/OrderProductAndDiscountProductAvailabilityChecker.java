package com.andreemeilioc.eunoia_e_comm.orders.models.entities;

import java.math.BigDecimal;

public interface OrderProductAndDiscountProductAvailabilityChecker {
    String getProductIdChecker();
    String getDiscountIdChecker();
    BigDecimal getQuantityChecker();
}
