package com.andreemeilioc.eunoia_e_comm.payments.repositories;

import com.andreemeilioc.eunoia_e_comm.payments.models.entities.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, String> {
}
