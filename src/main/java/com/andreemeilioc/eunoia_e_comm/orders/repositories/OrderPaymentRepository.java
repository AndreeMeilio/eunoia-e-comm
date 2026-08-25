package com.andreemeilioc.eunoia_e_comm.orders.repositories;

import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderPaymentRepository extends JpaRepository<OrderPayment, String> {
}
