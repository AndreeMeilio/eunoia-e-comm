package com.andreemeilioc.eunoia_e_comm.orders.mappers;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Address;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses.*;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.Order;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderPayment;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderShipment;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderStatusTrace;
import com.andreemeilioc.eunoia_e_comm.payments.models.entities.Payment;
import com.andreemeilioc.eunoia_e_comm.shipments.models.entities.Shipment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    @Mappings({
            @Mapping(source = "orderItems", target = "items"),
            @Mapping(source = "orderShipment", target = "shipment"),
            @Mapping(source = "orderPayments", target = "payments"),
            @Mapping(source = "account.accountProfile.email", target = "account.email"),
            @Mapping(target = "totalProducts", expression = "java(order.getOrderItems().size())"),
            @Mapping(source = "orderDiscounts", target = "discounts")
    })
    OrderCompleteWritingResponse orderEntityToCompleteWritingResponse(Order order);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "createdAt", ignore = true),
            @Mapping(target = "updatedAt", ignore = true),
            @Mapping(target = "createdBy", ignore = true),
            @Mapping(target = "updatedBy", ignore = true)
//            @Mapping(target = "version", ignore = true)
    })
    OrderShipment orderShipmentAndAddressToEntity(Shipment shipment, Address address);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "createdAt", ignore = true),
            @Mapping(target = "updatedAt", ignore = true),
    })
    OrderPayment paymentToOrderPaymentEntity(Payment payment);

    @Mappings({
            @Mapping(target = "totalProducts", expression = "java(order.getOrderItems().size())")
    })
    OrderBasicResponse orderEntityToBasicResponse(Order order);

    OrderPaymentBasicResponse orderPaymentEntityToBasicResponse(OrderPayment orderPayment);

    @Mappings({
            @Mapping(target = "totalProducts", expression = "java(order.getOrderItems().size())")
    })
    OrderUpdateStatusResponse orderEntityToUpdateStatusResponse(Order order);
    OrderStatusTraceWithDocumentsResponse
    orderStatusEntityToWithDocumentResponse(OrderStatusTrace orderStatusTrace);

    @Mappings({
            @Mapping(target = "statusChangeDate", ignore = true),
            @Mapping(target = "reason", ignore = true),
            @Mapping(target = "totalProducts", expression = "java(order.getOrderItems().size())")

    })
    OrderCancelationResponse orderEntityToCancelationResponse(Order order);
}
