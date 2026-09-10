package com.andreemeilioc.eunoia_e_comm.orders.repositories;

import com.andreemeilioc.eunoia_e_comm.orders.models.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, String>, JpaSpecificationExecutor<Order> {
    boolean existsByIdAndAccountId(String orderId, String accountId);
}
