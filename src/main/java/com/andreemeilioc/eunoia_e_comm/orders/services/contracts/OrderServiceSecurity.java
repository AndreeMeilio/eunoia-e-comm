package com.andreemeilioc.eunoia_e_comm.orders.services.contracts;

import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.orders.repositories.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class OrderServiceSecurity {
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private AuthUtils authUtils;

    public boolean checkForOwnership(String orderId){
        return orderRepository.existsByIdAndAccountId(orderId, authUtils.getActiveAccountId());
    }
}
