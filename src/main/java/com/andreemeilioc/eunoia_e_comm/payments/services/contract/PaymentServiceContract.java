package com.andreemeilioc.eunoia_e_comm.payments.services.contract;

import com.andreemeilioc.eunoia_e_comm.payments.models.dtos.requests.PaymentWritingRequest;
import com.andreemeilioc.eunoia_e_comm.payments.models.dtos.responses.PaymentBasicResponse;
import org.springframework.data.domain.Page;

public interface PaymentServiceContract {
    Page<PaymentBasicResponse> getAllPayment(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    );
    PaymentBasicResponse detailPayment(String paymentId);
    PaymentBasicResponse createPayment(PaymentWritingRequest request);

    PaymentBasicResponse updatePayment(PaymentWritingRequest request, String paymentId);
}
