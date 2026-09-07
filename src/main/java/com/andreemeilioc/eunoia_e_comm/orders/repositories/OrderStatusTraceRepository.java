package com.andreemeilioc.eunoia_e_comm.orders.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.Order;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderStatusTrace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderStatusTraceRepository extends JpaRepository<OrderStatusTrace, String> {

    List<OrderStatusTrace> findByOrderOrderByCreatedAtDesc(Order order);

}
