package com.andreemeilioc.eunoia_e_comm.orders.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.Order;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderStatusEnum;
import org.springframework.data.jpa.domain.Specification;

public class OrderSpecification {
    public static Specification<Order> accountEqual(Account account){
        return (root, query, criteriaBuilder) -> {
            if (account == null) return null;

            return criteriaBuilder.equal(
                    root.get("account"),
                    account
            );
        };
    }

    public static Specification<Order> orderStatusEqual(OrderStatusEnum orderStatusEnum){
        return (root, query, criteriaBuilder) -> {
            if (orderStatusEnum == null || orderStatusEnum.name().isEmpty()) return null;

            return criteriaBuilder.equal(
                    root.get("orderStatus"),
                    orderStatusEnum
            );
        };
    }
}
