package com.andreemeilioc.eunoia_e_comm.orders.repositories;

import com.andreemeilioc.eunoia_e_comm.orders.models.entities.Order;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface OrderRepository extends JpaRepository<Order, String>, JpaSpecificationExecutor<Order> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select od from Order od
        where od.id = :id
    """)
    Optional<Order> findByIdForUpdate(@Param("id") String s);

    @Query("""
        select od from Order od
        left join fetch od.account oda
        left join fetch oda.accountProfile odaap
        left join fetch od.orderShipment odos
        left join fetch od.orderPayments odop
        left join fetch od.orderItems odoi
        left join fetch od.orderDiscounts odod
        where od.id = :orderId
    """)
    Optional<Order> getDetailOrder(String orderId);

    @Query("""
        select od from Order od
        left join fetch od.orderItems odoi
        where od.id in :ids
    """)
    Set<Order> getAllOrderByIdsIn(@Param("ids") List<String> ids);

    boolean existsByIdAndAccountId(String orderId, String accountId);
}
