package com.andreemeilioc.eunoia_e_comm.orders.repositories;

import com.andreemeilioc.eunoia_e_comm.orders.models.entities.Order;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderPaymentRepository extends JpaRepository<OrderPayment, String> {
    Optional<OrderPayment> findFirstByOrderOrderByAttemptCounterDesc(Order order);
}
