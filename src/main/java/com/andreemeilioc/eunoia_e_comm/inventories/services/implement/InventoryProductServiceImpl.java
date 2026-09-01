package com.andreemeilioc.eunoia_e_comm.inventories.services.implement;

import com.andreemeilioc.eunoia_e_comm.inventories.services.contract.InventoryProductServiceContract;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class InventoryProductServiceImpl implements InventoryProductServiceContract {

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    @Override
    public void processUpdateProductStockDecreasion(Product product, BigDecimal quantity) {
        final BigDecimal newStockNumber = product.getStock().subtract(quantity);
        if (newStockNumber.compareTo(BigDecimal.ZERO) < 0)
            throw new RuntimeException("Stock product is not enough for order");

        product.setStock(newStockNumber);
    }

    @Override
    public void processUpdateProductStockIncreasion(Product product, BigDecimal quantity) {
        final BigDecimal newStockNumber = product.getStock().add(quantity);
        product.setStock(newStockNumber);
    }
}
