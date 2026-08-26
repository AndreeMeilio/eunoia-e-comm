package com.andreemeilioc.eunoia_e_comm.orders.services.contracts;

import java.math.BigDecimal;

@FunctionalInterface
public interface TotalItemPriceCallback {
    void execute(BigDecimal totalItemPrice);
}
