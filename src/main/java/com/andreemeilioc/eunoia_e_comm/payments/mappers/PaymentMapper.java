package com.andreemeilioc.eunoia_e_comm.payments.mappers;

import com.andreemeilioc.eunoia_e_comm.payments.models.dtos.requests.PaymentWritingRequest;
import com.andreemeilioc.eunoia_e_comm.payments.models.dtos.responses.PaymentBasicResponse;
import com.andreemeilioc.eunoia_e_comm.payments.models.entities.Payment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMapper {
    Payment paymentWritingRequestToEntity(PaymentWritingRequest request);

    PaymentBasicResponse paymentEntityToBasicResponse(Payment payment);
}
