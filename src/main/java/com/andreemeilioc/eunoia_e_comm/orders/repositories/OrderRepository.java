package com.andreemeilioc.eunoia_e_comm.orders.repositories;

import com.andreemeilioc.eunoia_e_comm.orders.models.entities.Order;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, String>, JpaSpecificationExecutor<Order> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Override
    Optional<Order> findById(String s);

    boolean existsByIdAndAccountId(String orderId, String accountId);
}
