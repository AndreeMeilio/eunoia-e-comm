package com.andreemeilioc.eunoia_e_comm.orders.services.services;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Address;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountAddressRepository;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.orders.mappers.OrderMapper;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.requests.OrderWritingRequest;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses.OrderCompleteWritingResponse;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.*;
import com.andreemeilioc.eunoia_e_comm.orders.repositories.OrderItemRepository;
import com.andreemeilioc.eunoia_e_comm.orders.repositories.OrderPaymentRepository;
import com.andreemeilioc.eunoia_e_comm.orders.repositories.OrderRepository;
import com.andreemeilioc.eunoia_e_comm.orders.repositories.OrderShipmentRepository;
import com.andreemeilioc.eunoia_e_comm.orders.services.contracts.OrderServiceContract;
import com.andreemeilioc.eunoia_e_comm.payments.models.entities.Payment;
import com.andreemeilioc.eunoia_e_comm.payments.repositories.PaymentRepository;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductQuantityWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductRepository;
import com.andreemeilioc.eunoia_e_comm.shipments.models.entities.Shipment;
import com.andreemeilioc.eunoia_e_comm.shipments.repositories.ShipmentRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class OrderServiceImpl implements OrderServiceContract{
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderItemRepository orderItemRepository;
    @Autowired
    private OrderPaymentRepository orderPaymentRepository;
    @Autowired
    private OrderShipmentRepository orderShipmentRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private ShipmentRepository shipmentRepository;
    @Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private AccountAddressRepository addressRepository;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private AuthUtils authUtils;

    @Value("${spring.app.payment.expirationTime}")
    private Long paymentExpirationTime;

    @Override
    public OrderCompleteWritingResponse detailOrder(String orderId) {
        return orderMapper.orderEntityToCompleteWritingResponse(
                orderRepository.findById(orderId).orElseThrow(
                        () -> new ResourceNotFoundException("Order with id " + orderId + " has not found")
                )
        );
    }

    @Transactional
    @Override
    public OrderCompleteWritingResponse createOrder(OrderWritingRequest request) {
        final Account account = authUtils.getActiveAccount();

        BigDecimal totalPriceForOrder = new BigDecimal("0.0");

        Set<OrderItem> orderItems = new HashSet<>();
        for (ProductQuantityWritingRequest product: request.getProducts()){
            final Product tempProduct = productRepository.findById(product.getProductId()).orElseThrow(
                    () -> new ResourceNotFoundException("Product with id " + product.getProductId() + " has not found")
            );

            BigDecimal tempProductUnitPriceBeforeDiscount = new BigDecimal(String.valueOf(tempProduct.getUnitPrice()));
            BigDecimal tempProductUnitPriceAfterDiscount = new BigDecimal(String.valueOf(tempProduct.getUnitPrice()));

            BigDecimal tempTotalPriceItem = new BigDecimal(
                    String.valueOf(tempProductUnitPriceAfterDiscount.multiply(product.getQuantity()))
            );

            OrderItem tempOrderItem = new OrderItem();
            tempOrderItem.setProductId(tempProduct.getId());
            tempOrderItem.setProductName(tempProduct.getProductName());
            tempOrderItem.setProductUnitPriceBeforeDiscount(tempProductUnitPriceBeforeDiscount);
            tempOrderItem.setProductUnitPriceAfterDiscount(tempProductUnitPriceAfterDiscount);
            tempOrderItem.setDiscountName("");
            tempOrderItem.setDiscountValue(0);
            tempOrderItem.setQuantity(product.getQuantity());
            tempOrderItem.setTotalPrice(tempTotalPriceItem);

            orderItems.add(tempOrderItem);
            totalPriceForOrder = totalPriceForOrder.add(tempTotalPriceItem);
        }
        Order order = new Order(
                LocalDateTime.now(),
                totalPriceForOrder,
                totalPriceForOrder,
                OrderStatusEnum.PENDING,
                account
        );
        order = orderRepository.save(order);

        final Shipment shipment = shipmentRepository.findById(request.getShipmentId()).orElseThrow(
                () -> new ResourceNotFoundException("Shipment with id " + request.getShipmentId() + " has not found")
        );
        final Address address = addressRepository.findById(request.getAddressId()).orElseThrow(
                () -> new ResourceNotFoundException("Address with id " + request.getAddressId() + " has not found")
        );

        OrderShipment orderShipment = orderMapper.orderShipmentAndAddressToEntity(shipment, address);
        orderShipment.setOrder(order);

        final Payment payment = paymentRepository.findById(request.getPaymentId()).orElseThrow(
                () -> new ResourceNotFoundException("Payment with id " + request.getPaymentId() + " has not found")
        );

        OrderPayment orderPayment = orderMapper.paymentToOrderPaymentEntity(payment);
        orderPayment.setAttemptCounter(1);
        orderPayment.setPaymentStatus(OrderPaymentStatusEnum.PENDING);
        orderPayment.setPaymentExpired(LocalDateTime.now().plusHours(paymentExpirationTime));
        orderPayment.setPaymentAmount(BigDecimal.ZERO);
        orderPayment.setOrder(order);

        Order finalOrder = order;
        orderItems = new HashSet<>(
                orderItemRepository.saveAll(orderItems.stream().peek(
                        item -> item.setOrder(finalOrder)
                ).toList())
        );
        orderShipment = orderShipmentRepository.save(orderShipment);
        orderPayment = orderPaymentRepository.save(orderPayment);

        order.setOrderItems(orderItems);
        order.setOrderShipment(orderShipment);
        order.getOrderPayments().add(orderPayment);

        return orderMapper.orderEntityToCompleteWritingResponse(order);
    }
}
