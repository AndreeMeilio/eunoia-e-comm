package com.andreemeilioc.eunoia_e_comm.orders.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderItem;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, String> {
    boolean existsByOrderAccountAndOrderOrderStatusAndProductId(Account account, OrderStatusEnum orderStatusEnum, String productId);
}
