package com.andreemeilioc.eunoia_e_comm.orders.services.services;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Address;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountAddressRepository;
import com.andreemeilioc.eunoia_e_comm.carts.models.entities.Cart;
import com.andreemeilioc.eunoia_e_comm.carts.models.entities.CartItem;
import com.andreemeilioc.eunoia_e_comm.carts.repositories.CartRepository;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceUniqueException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import com.andreemeilioc.eunoia_e_comm.discounts.repositories.DiscountRepository;
import com.andreemeilioc.eunoia_e_comm.discounts.services.contract.DiscountServiceContract;
import com.andreemeilioc.eunoia_e_comm.documents.services.contract.DocumentServiceContract;
import com.andreemeilioc.eunoia_e_comm.inventories.models.enums.InventoryReferenceType;
import com.andreemeilioc.eunoia_e_comm.inventories.services.contract.InventoryProductServiceContract;
import com.andreemeilioc.eunoia_e_comm.inventories.services.contract.InventoryTransactionAuditServiceContract;
import com.andreemeilioc.eunoia_e_comm.orders.mappers.OrderMapper;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.requests.*;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses.*;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.*;
import com.andreemeilioc.eunoia_e_comm.orders.repositories.*;
import com.andreemeilioc.eunoia_e_comm.orders.services.contracts.OrderServiceContract;
import com.andreemeilioc.eunoia_e_comm.orders.services.contracts.PostProcessOrderItemCallback;
import com.andreemeilioc.eunoia_e_comm.payments.models.entities.Payment;
import com.andreemeilioc.eunoia_e_comm.payments.repositories.PaymentRepository;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductQuantityWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductCalculatedDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductRepository;
import com.andreemeilioc.eunoia_e_comm.shipments.models.entities.Shipment;
import com.andreemeilioc.eunoia_e_comm.shipments.repositories.ShipmentRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.nio.file.Paths;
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
    private CartRepository cartRepository;
    @Autowired
    private AccountAddressRepository addressRepository;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private AuthUtils authUtils;
    @Autowired
    private DiscountRepository discountRepository;
    @Autowired
    private DiscountServiceContract discountServiceContract;
    @Autowired
    private OrderStatusTraceRepository orderStatusTraceRepository;
    @Autowired
    private OrderStatusTraceDocumentRepository orderStatusTraceDocumentRepository;
    @Autowired
    private OrderDiscountRepository orderDiscountRepository;
    @Autowired
    private DocumentServiceContract documentServiceContract;
    @Autowired
    private InventoryTransactionAuditServiceContract inventoryTransactionAuditServiceContract;
    @Autowired
    private InventoryProductServiceContract inventoryProductServiceContract;

    @Value("${spring.app.payment.expirationTime}")
    private Long paymentExpirationTime;
    @Value("${spring.app.orders-status-traces.resource.location}")
    private String orderStatusTraceDocumentLocation;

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

        Order order = new Order(
                LocalDateTime.now(),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                OrderStatusEnum.PENDING,
                account
        );
        order = orderRepository.save(order);

        final Order immutableOrder = order;
        Set<OrderItem> orderItems = this.<ProductQuantityWritingRequest>processAllOrderItem(request.getProducts(), (postItem -> {
            immutableOrder.setTotalPriceBeforeDiscount(immutableOrder.getTotalPriceBeforeDiscount().add(postItem.getOrderItem().getTotalPrice()));
            immutableOrder.setTotalPriceAfterDiscount(immutableOrder.getTotalPriceAfterDiscount().add(postItem.getOrderItem().getTotalPrice()));

            inventoryProductServiceContract.processUpdateProductStock(postItem.getProduct(), postItem.getQuantity());
            inventoryTransactionAuditServiceContract.subtractionOrderInventoryAudit(postItem.getProduct(), InventoryReferenceType.ORDER, immutableOrder.getId(), postItem.getQuantity());
        }));

        order.setTotalPriceBeforeDiscount(immutableOrder.getTotalPriceBeforeDiscount());
        order.setTotalPriceAfterDiscount(immutableOrder.getTotalPriceAfterDiscount());
        order = processEssentialOrderData(order, orderItems, request.getShipmentId(), request.getAddressId(), request.getPaymentId());
        order = processOrderDiscount(order, request.getDiscounts());

        return orderMapper.orderEntityToCompleteWritingResponse(order);
    }

    @Transactional
    @Override
    public OrderCompleteWritingResponse createOrderFromCart(OrderEssentialRequest request) {
        final Account account = authUtils.getActiveAccount();
        final Cart cart = cartRepository.findByAccount(account).orElseThrow(
                () -> new ResourceNotFoundException("Cart in this account has not found")
        );
        if (cart.getCartItems() == null || cart.getCartItems().isEmpty())
            throw new ResourceUniqueException("Product in cart with id " + cart.getId() + " is empty");

        Order order = new Order(
                LocalDateTime.now(),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                OrderStatusEnum.PENDING,
                account
        );
        order = orderRepository.save(order);

        final Order immutableOrder = order;
        Set<OrderItem> orderItems = this.<CartItem>processAllOrderItem(cart.getCartItems().stream().toList(), (postItem -> {
            immutableOrder.setTotalPriceBeforeDiscount(immutableOrder.getTotalPriceBeforeDiscount().add(postItem.getOrderItem().getTotalPrice()));
            immutableOrder.setTotalPriceAfterDiscount(immutableOrder.getTotalPriceAfterDiscount().add(postItem.getOrderItem().getTotalPrice()));

            inventoryProductServiceContract.processUpdateProductStock(postItem.getProduct(), postItem.getQuantity());
            inventoryTransactionAuditServiceContract.subtractionOrderInventoryAudit(postItem.getProduct(), InventoryReferenceType.ORDER, immutableOrder.getId(), postItem.getQuantity());
        }));

        order.setTotalPriceBeforeDiscount(immutableOrder.getTotalPriceBeforeDiscount());
        order.setTotalPriceAfterDiscount(immutableOrder.getTotalPriceAfterDiscount());
        order = processEssentialOrderData(order, orderItems, request.getShipmentId(), request.getAddressId(), request.getPaymentId());
        order = processOrderDiscount(order, request.getDiscounts());

        return orderMapper.orderEntityToCompleteWritingResponse(order);
    }

    @Override
    public OrderStatusTraceWithDocumentsResponse getDetailStatusTrace(String statusTraceId) {
        return orderMapper.orderStatusEntityToWithDocumentResponse(orderStatusTraceRepository.findById(statusTraceId).orElseThrow(
                () -> new ResourceNotFoundException("Order status trace with id " + statusTraceId + " has not found")
        ));
    }

    @Override
    public OrderStatusTraceWithDocumentsResponse addOrderStatusTraceDocuments(String statusTraceId, List<MultipartFile> documents) {
        final OrderStatusTrace orderStatusTrace = orderStatusTraceRepository.findById(statusTraceId).orElseThrow(
                () -> new ResourceNotFoundException("Order status trace with id " + statusTraceId + " has not found")
        );

        if (documents != null & !documents.isEmpty()){
            try {
                List<OrderStatusTraceDocument> orderStatusTraceDocuments = new ArrayList<>();

                for (MultipartFile file : documents){
                    Path orderStatusTraceDocumentPath = documentServiceContract.uploadFileDocument(file, orderStatusTraceDocumentLocation, orderStatusTrace.getId());
                    if (orderStatusTraceDocumentPath != null){
                        orderStatusTraceDocuments.add(new OrderStatusTraceDocument(orderStatusTraceDocumentPath.getFileName().toString(), orderStatusTrace));
                    }
                }

                orderStatusTrace.getDocuments().addAll(orderStatusTraceDocumentRepository.saveAll(orderStatusTraceDocuments));
            } catch (IOException ignored){}
        }

        return orderMapper.orderStatusEntityToWithDocumentResponse(orderStatusTrace);
    }

    @Transactional
    @Override
    public Boolean clearOrderStatusTraceDocuments(String statusTraceId) {
        final OrderStatusTrace orderStatusTrace = orderStatusTraceRepository.findById(statusTraceId).orElseThrow(
                () -> new ResourceNotFoundException("Order status trace with id " + statusTraceId + " has not found")
        );

        if (orderStatusTrace.getDocuments() != null && !orderStatusTrace.getDocuments().isEmpty()){
            for (OrderStatusTraceDocument document : orderStatusTrace.getDocuments()){
                Path path = Paths.get(orderStatusTraceDocumentLocation, document.getDocument());

                try {
                    documentServiceContract.deleteFileDocument(path.toString());
                } catch (IOException ignored){}
            }

            orderStatusTrace.getDocuments().clear();
        }

        return true;
    }

    @Transactional
    @Override
    public Boolean deleteOrderStatusTraceDocuments(String statusTraceDocumentId) {
        final OrderStatusTraceDocument orderStatusTraceDocument = orderStatusTraceDocumentRepository.findById(statusTraceDocumentId).orElseThrow(
                () -> new ResourceNotFoundException("Order status trace document with id " + statusTraceDocumentId + " has not found")
        );

        Path path = Paths.get(orderStatusTraceDocumentLocation, orderStatusTraceDocument.getDocument());

        try {
            documentServiceContract.deleteFileDocument(path.toString());
        } catch (IOException ignored){}

        OrderStatusTrace orderStatusTrace = orderStatusTraceDocument.getStatusTrace();
        orderStatusTrace.getDocuments().remove(orderStatusTraceDocument);

        return true;
    }

    @Override
    public Resource viewOrderStatusTraceDocument(String fileName) {
        Path filePath = Paths.get(orderStatusTraceDocumentLocation).resolve(Paths.get(fileName));

        Resource resource = null;
        try {
            resource = documentServiceContract.viewFileDocument(filePath.toString());
        } catch (IOException ignored){}

        return resource;
    }

    @Override
    public Page<OrderBasicResponse> getAllOrdersByAccount(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder,
            String status
    ) {
        final Account account = authUtils.getActiveAccount();
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        Page<Order> orders = Page.empty();

        try {
            orders = orderRepository.findAllByOrderStatusAndAccount(pageable, OrderStatusEnum.valueOf(status.toUpperCase()), account);
        } catch (IllegalArgumentException exception){
            orders = orderRepository.findAllByAccount(pageable, account);
        }

        return orders.map(order -> orderMapper.orderEntityToBasicResponse(order));
    }

    @Transactional
    @Override
    public OrderPaymentBasicResponse orderPaymentCheckStatus(OrderPaymentCheckStatusRequest request) {
        OrderPayment orderPayment = orderPaymentRepository.findById(request.getOrderPaymentId()).orElseThrow(
                () -> new ResourceNotFoundException("Order Payment with id " + request.getOrderPaymentId() + " has not found")
        );
        orderPayment.setPaymentStatus(OrderPaymentStatusEnum.valueOf(request.getOrderPaymentStatus()));
        if (request.getOrderPaymentStatus().equals(OrderPaymentStatusEnum.PAID.name())){
            orderPayment.setPaymentAmount(request.getOrderPaymentAmount());
            orderPayment.setPaymentDate(LocalDateTime.now());
        }

        return orderMapper.orderPaymentEntityToBasicResponse(orderPayment);
    }

    @Override
    public OrderPaymentBasicResponse orderGenerateNewPayment(OrderGenerateNewPaymentRequest request) {
        final Order order = orderRepository.getReferenceById(request.getOrderId());
        final Payment payment = paymentRepository.findById(request.getPaymentId()).orElseThrow(
                () -> new ResourceNotFoundException("Payment with id " + request.getPaymentId() + " has not found")
        );
        final OrderPayment latestPaymentOrder = orderPaymentRepository.findFirstByOrderOrderByAttemptCounterDesc(order).orElseGet(() -> {
            OrderPayment emptyLatestPaymentOrder = new OrderPayment();
            emptyLatestPaymentOrder.setAttemptCounter(0);
            return emptyLatestPaymentOrder;
        });

        OrderPayment newPaymentOrder = new OrderPayment(
                latestPaymentOrder.getAttemptCounter() + 1,
                payment.getPaymentMethod(),
                payment.getPaymentFee(),
                payment.getPaymentFeeType(),
                OrderPaymentStatusEnum.PENDING,
                LocalDateTime.now().plusHours(paymentExpirationTime),
                BigDecimal.ZERO,
                order
        );

        return orderMapper.orderPaymentEntityToBasicResponse(orderPaymentRepository.save(newPaymentOrder));
    }

    @Transactional
    @Override
    public OrderUpdateStatusResponse orderUpdateStatus(OrderUpdateStatusRequest request, List<MultipartFile> documents) {
        Order order = orderRepository.findById(request.getOrderId()).orElseThrow(
                () -> new ResourceNotFoundException("Order with id " + request.getOrderId() + " has not found")
        );

        OrderStatusTrace orderStatusTrace = new OrderStatusTrace(
                request.getTraceCode(),
                request.getNotes(),
                order.getOrderStatus(),
                OrderStatusEnum.valueOf(request.getNewStatus()),
                LocalDateTime.now(),
                order
        );

        orderStatusTrace = orderStatusTraceRepository.save(orderStatusTrace);

        if (documents != null && !documents.isEmpty()){
            try {
                List<OrderStatusTraceDocument> orderStatusTraceDocuments = new ArrayList<>();

                for (MultipartFile file : documents){
                    Path orderStatusTraceDocumentPath = documentServiceContract.uploadFileDocument(file, orderStatusTraceDocumentLocation, orderStatusTrace.getId());
                    if (orderStatusTraceDocumentPath != null){
                        orderStatusTraceDocuments.add(new OrderStatusTraceDocument(orderStatusTraceDocumentPath.getFileName().toString(), orderStatusTrace));
                    }
                }

                orderStatusTrace.getDocuments().addAll(orderStatusTraceDocumentRepository.saveAll(orderStatusTraceDocuments));
            } catch (IOException ignored){}
        }

        order.setOrderStatus(OrderStatusEnum.valueOf(request.getNewStatus()));
        order.getStatusTraces().add(orderStatusTrace);

        return orderMapper.orderEntityToUpdateStatusResponse(order);
    }

    private OrderItem processOrderItemFromProduct(Product product, BigDecimal quantity, Discount discount){
        ProductCalculatedDiscountResponse calculatedDiscountResponse = discountServiceContract.calculateProductDiscount(product, discount);

        BigDecimal tempTotalPriceItem = new BigDecimal(
                String.valueOf(calculatedDiscountResponse.getProductWithDiscount().getProductUnitPriceAfterDiscount().multiply(quantity))
        ).setScale(2, RoundingMode.HALF_UP);

        OrderItem tempOrderItem = new OrderItem();
        tempOrderItem.setProductId(product.getId());
        tempOrderItem.setProductName(product.getProductName());
        tempOrderItem.setProductUnitPriceBeforeDiscount(calculatedDiscountResponse.getProductWithDiscount().getProductUnitPriceBeforeDiscount());
        tempOrderItem.setProductUnitPriceAfterDiscount(calculatedDiscountResponse.getProductWithDiscount().getProductUnitPriceAfterDiscount());
        tempOrderItem.setDiscountName(calculatedDiscountResponse.getDiscount() != null ? calculatedDiscountResponse.getDiscount().getDiscountName() : null);
        tempOrderItem.setDiscountValue(calculatedDiscountResponse.getDiscount() != null ? calculatedDiscountResponse.getDiscount().getDiscountValue() : null);
        tempOrderItem.setDiscountValueType(calculatedDiscountResponse.getDiscount() != null ? calculatedDiscountResponse.getDiscount().getDiscountValueType() : null);
        tempOrderItem.setQuantity(quantity);
        tempOrderItem.setTotalPrice(tempTotalPriceItem);

        return tempOrderItem;
    }

    private <T> Set<OrderItem> processAllOrderItem(List<T> products, PostProcessOrderItemCallback postOrderItem){

        Set<OrderItem> orderItems = new HashSet<>();
        for (T product: products){
            Product tempProduct = new Product();
            BigDecimal tempQuantity = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            Discount tempDiscount = null;

            if (product instanceof ProductQuantityWritingRequest){
                tempProduct = productRepository.findById(((ProductQuantityWritingRequest) product).getProductId()).orElseThrow(
                        () -> new ResourceNotFoundException("Product with id " + ((ProductQuantityWritingRequest) product).getProductId() + " has not found")
                );
                tempQuantity = ((ProductQuantityWritingRequest) product).getQuantity();

                if (
                        ((ProductQuantityWritingRequest) product).getDiscountId() != null &&
                        !(((ProductQuantityWritingRequest) product).getDiscountId().isEmpty())
                ){
                    try {
                        tempDiscount = discountRepository.findById(((ProductQuantityWritingRequest) product).getDiscountId()).orElseThrow();
                    } catch (Exception ignored){}
                }


            } else if (product instanceof CartItem){
                tempProduct = ((CartItem) product).getProduct();
                tempQuantity = ((CartItem) product).getQuantity();
                tempDiscount = ((CartItem) product).getDiscount();
            }

            OrderItem tempOrderItem = processOrderItemFromProduct(tempProduct, tempQuantity, tempDiscount);

            orderItems.add(tempOrderItem);

            postOrderItem.execute(new PostProcessOrderItemResponse(
                    tempOrderItem,
                    tempProduct,
                    tempQuantity
            ));
        }

        return orderItems;
    }

    private Order processEssentialOrderData(Order order, Set<OrderItem> orderItems, String shipmentId, String addressId, String paymentId){
        final Shipment shipment = shipmentRepository.findById(shipmentId).orElseThrow(
                () -> new ResourceNotFoundException("Shipment with id " + shipmentId + " has not found")
        );
        final Address address = addressRepository.findById(addressId).orElseThrow(
                () -> new ResourceNotFoundException("Address with id " + addressId + " has not found")
        );

        OrderShipment orderShipment = orderMapper.orderShipmentAndAddressToEntity(shipment, address);
        orderShipment.setOrder(order);

        final Payment payment = paymentRepository.findById(paymentId).orElseThrow(
                () -> new ResourceNotFoundException("Payment with id " + paymentId + " has not found")
        );

        OrderPayment orderPayment = orderMapper.paymentToOrderPaymentEntity(payment);
        orderPayment.setAttemptCounter(1);
        orderPayment.setPaymentStatus(OrderPaymentStatusEnum.PENDING);
        orderPayment.setPaymentExpired(LocalDateTime.now().plusHours(paymentExpirationTime));
        orderPayment.setPaymentAmount(BigDecimal.ZERO);
        orderPayment.setOrder(order);

        orderItems = new HashSet<>(
                orderItemRepository.saveAll(orderItems.stream().peek(
                        item -> item.setOrder(order)
                ).toList())
        );
        orderShipment = orderShipmentRepository.save(orderShipment);
        orderPayment = orderPaymentRepository.save(orderPayment);

        order.setOrderItems(orderItems);
        order.setOrderShipment(orderShipment);
        order.getOrderPayments().add(orderPayment);

        return order;
    }

    private Order processOrderDiscount(Order order, Set<String> discounts){
        if (discounts != null && !discounts.isEmpty()){
            Set<Discount> discountsOrder = discountRepository.findAllByIdInOrderByTypeDesc(discounts);

            OrderCalculatedDiscountResponse orderCalculatedDiscountResponse = discountServiceContract.calculateOrderDiscount(order, discountsOrder);
            order.setOrderDiscounts(new HashSet<>(orderDiscountRepository.saveAll(orderCalculatedDiscountResponse.getDiscounts())));
        }

        return order;
    }
}
