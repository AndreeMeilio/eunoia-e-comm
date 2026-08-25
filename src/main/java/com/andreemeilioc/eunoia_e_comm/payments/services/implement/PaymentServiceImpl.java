package com.andreemeilioc.eunoia_e_comm.payments.services.implement;

import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.payments.mappers.PaymentMapper;
import com.andreemeilioc.eunoia_e_comm.payments.models.dtos.requests.PaymentWritingRequest;
import com.andreemeilioc.eunoia_e_comm.payments.models.dtos.responses.PaymentBasicResponse;
import com.andreemeilioc.eunoia_e_comm.payments.models.entities.Payment;
import com.andreemeilioc.eunoia_e_comm.payments.models.entities.PaymentFeeTypeEnum;
import com.andreemeilioc.eunoia_e_comm.payments.repositories.PaymentRepository;
import com.andreemeilioc.eunoia_e_comm.payments.services.contract.PaymentServiceContract;
import com.andreemeilioc.eunoia_e_comm.shipments.mappers.ShipmentMapper;
import com.andreemeilioc.eunoia_e_comm.shipments.models.entities.Shipment;
import com.andreemeilioc.eunoia_e_comm.shipments.models.entities.ShipmentFeeTypeEnum;
import com.andreemeilioc.eunoia_e_comm.shipments.repositories.ShipmentRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class PaymentServiceImpl implements PaymentServiceContract {

    @Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private PaymentMapper paymentMapper;

    @Override
    public Page<PaymentBasicResponse> getAllPayment(Integer page, Integer size, String sortBy, String sortOrder) {
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        final Page<Payment> payments = paymentRepository.findAll(pageable);

        return payments.map(payment -> paymentMapper.paymentEntityToBasicResponse(payment));
    }

    @Override
    public PaymentBasicResponse detailPayment(String paymentId) {
        return paymentMapper.paymentEntityToBasicResponse(
                paymentRepository.findById(paymentId).orElseThrow(
                        () -> new ResourceNotFoundException("Payment with id " + paymentId + " has not been found")
                )
        );
    }

    @Override
    public PaymentBasicResponse createPayment(PaymentWritingRequest request) {
        return paymentMapper.paymentEntityToBasicResponse(
                paymentRepository.save(
                        paymentMapper.paymentWritingRequestToEntity(request)
                )
        );
    }

    @Transactional
    @Override
    public PaymentBasicResponse updatePayment(PaymentWritingRequest request, String paymentId) {
        Payment payment = paymentRepository.findById(paymentId).orElseThrow(
                () -> new ResourceNotFoundException("Payment with id " + paymentId + " has not been found")
        );
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentFee(request.getPaymentFee());
        payment.setPaymentFeeType(PaymentFeeTypeEnum.valueOf(request.getPaymentFeeType()));

        return paymentMapper.paymentEntityToBasicResponse(payment);
    }
}
