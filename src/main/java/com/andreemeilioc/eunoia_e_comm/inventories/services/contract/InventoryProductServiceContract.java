package com.andreemeilioc.eunoia_e_comm.inventories.services.contract;

import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;

import java.math.BigDecimal;

public interface InventoryProductServiceContract {
    void processUpdateProductStockDecreasion(Product product, BigDecimal quantity);

    void processUpdateProductStockIncreasion(Product product, BigDecimal quantity);
}
