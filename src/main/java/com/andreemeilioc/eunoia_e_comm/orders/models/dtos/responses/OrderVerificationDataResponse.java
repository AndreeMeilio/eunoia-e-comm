package com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Address;
import com.andreemeilioc.eunoia_e_comm.payments.models.entities.Payment;
import com.andreemeilioc.eunoia_e_comm.shipments.models.entities.Shipment;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderVerificationDataResponse {
    private Account account;
    private Shipment shipment;
    private Address address;
    private Payment payment;
}
