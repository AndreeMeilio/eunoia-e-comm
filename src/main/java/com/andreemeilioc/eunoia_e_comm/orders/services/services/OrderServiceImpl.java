package com.andreemeilioc.eunoia_e_comm.orders.services.services;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Address;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountAddressRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountRepository;
import com.andreemeilioc.eunoia_e_comm.carts.models.entities.Cart;
import com.andreemeilioc.eunoia_e_comm.carts.models.entities.CartItem;
import com.andreemeilioc.eunoia_e_comm.carts.repositories.CartRepository;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.BussinessRequirementInvalidException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceUniqueException;
import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import com.andreemeilioc.eunoia_e_comm.discounts.models.enums.DiscountTypeEnum;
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
import com.andreemeilioc.eunoia_e_comm.orders.models.enums.OrderPaymentStatusEnum;
import com.andreemeilioc.eunoia_e_comm.orders.models.enums.OrderStatusEnum;
import com.andreemeilioc.eunoia_e_comm.orders.repositories.*;
import com.andreemeilioc.eunoia_e_comm.orders.services.contracts.OrderServiceContract;
import com.andreemeilioc.eunoia_e_comm.payments.models.entities.Payment;
import com.andreemeilioc.eunoia_e_comm.payments.repositories.PaymentRepository;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.ProductQuantityWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductCalculatedDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.models.enums.ProductStatusEnum;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductRepository;
import com.andreemeilioc.eunoia_e_comm.shipments.models.entities.Shipment;
import com.andreemeilioc.eunoia_e_comm.shipments.repositories.ShipmentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class OrderServiceImpl implements OrderServiceContract{
    private final AccountRepository accountRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderPaymentRepository orderPaymentRepository;
    private final OrderShipmentRepository orderShipmentRepository;
    private final ProductRepository productRepository;
    private final ShipmentRepository shipmentRepository;
    private final PaymentRepository paymentRepository;
    private final CartRepository cartRepository;
    private final AccountAddressRepository addressRepository;
    private final OrderMapper orderMapper;
    private final AuthUtils authUtils;
    private final DiscountRepository discountRepository;
    private final DiscountServiceContract discountServiceContract;
    private final OrderStatusTraceRepository orderStatusTraceRepository;
    private final OrderStatusTraceDocumentRepository orderStatusTraceDocumentRepository;
    private final OrderDiscountRepository orderDiscountRepository;
    private final DocumentServiceContract documentServiceContract;
    private final InventoryTransactionAuditServiceContract inventoryTransactionAuditServiceContract;
    private final InventoryProductServiceContract inventoryProductServiceContract;

    @Value("${spring.app.payment.expirationTime}")
    private Long paymentExpirationTime;
    @Value("${spring.app.orders-status-traces.resource.location}")
    private String orderStatusTraceDocumentLocation;
    @Value("${spring.app.max-image-order-status-trace}")
    private int maxImagesOrderStatusTrace;

    List<OrderStatusEnum> allowedOrderCancelationOrderStatus = List.of(
            OrderStatusEnum.PENDING
    );

    @Transactional
    @Override
    public OrderCompleteWritingResponse detailOrder(String orderId) {
        return orderMapper.orderEntityToCompleteWritingResponse(
                orderRepository.getDetailOrder(orderId).orElseThrow(
                        () -> new ResourceNotFoundException("Order with id " + orderId + " has not found")
                )
        );
    }

    @Transactional
    @Override
    public OrderCompleteWritingResponse createOrder(OrderWritingRequest request) {
        // VERIFICATION DATA AND REQUEST ORDER
        final OrderVerificationDataResponse orderVerification = orderVerificationEssentialsData(
                request.getShipmentId(),
                request.getAddressId(),
                request.getPaymentId()
        );
        if (request.getProducts() == null || request.getProducts().isEmpty())
            throw new BussinessRequirementInvalidException("Product item of the order cannot be empty");

        // VERIFICATION PRODUCT QUANTITY AVAILABLE
        List<PostCheckAvailabilityProductQuantityResponse> itemsChecked = this.<ProductQuantityWritingRequest>checkAvailabilityQuantityAndDiscountProduct(request.getProducts());

        // CREATE ORDER
        Order order = new Order(
                LocalDateTime.now(),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                OrderStatusEnum.PENDING,
                orderVerification.getAccount()
        );

        // PROCESS ORDER ITEM SNAPSHOT & PRODUCT QUANTITY & INVENTORY AUDIT
        Order finalOrder = order;
        List<OrderItem> orderitems = itemsChecked.stream().map(item -> {
            final OrderItem orderItem = processOrderItemFromProduct(item.getProduct(), item.getQuantity(), item.getDiscount(), finalOrder);

            inventoryProductServiceContract.processUpdateProductStockDecreasion(item.getProduct(), item.getQuantity());
            inventoryTransactionAuditServiceContract.subtractionOrderInventoryAudit(item.getProduct(), InventoryReferenceType.ORDER, finalOrder.getId(), item.getQuantity());

            finalOrder.setTotalPriceBeforeDiscount(finalOrder.getTotalPriceBeforeDiscount().add(orderItem.getTotalPrice()));
            finalOrder.setTotalPriceAfterDiscount(finalOrder.getTotalPriceAfterDiscount().add(orderItem.getTotalPrice()));

            return orderItem;
        }).toList();

        order.getOrderItems().addAll(orderitems);
        order.setTotalPriceBeforeDiscount(finalOrder.getTotalPriceBeforeDiscount());

        return orderMapper.orderEntityToCompleteWritingResponse(
                processEssentialOrderData(
                        processOrderDiscount(
                                order,
                                request.getDiscounts(),
                                itemsChecked.getFirst().getProduct().getSeller()
                        ),
                        orderVerification.getShipment(),
                        orderVerification.getPayment(),
                        orderVerification.getAddress()
                )
        );
    }

    @Transactional
    @Override
    public OrderCompleteWritingResponse createOrderFromCart(OrderEssentialRequest request) {

        // VERIFICATION DATA AND REQUEST ORDER
        final OrderVerificationDataResponse orderVerification = orderVerificationEssentialsData(
                request.getShipmentId(),
                request.getAddressId(),
                request.getPaymentId()
        );

        final Cart cart = cartRepository.findByAccount(orderVerification.getAccount()).orElseThrow(
                () -> new ResourceNotFoundException("Cart in this account has not found")
        );
        if (cart.getCartItems() == null || cart.getCartItems().isEmpty())
            throw new ResourceUniqueException("Product in cart with id " + cart.getId() + " is empty");

        // VERIFICATION PRODUCT QUANTITY AVAILABLE
        List<PostCheckAvailabilityProductQuantityResponse> itemsChecked = this.<CartItem>checkAvailabilityQuantityAndDiscountProduct(cart.getCartItems().stream().toList());

        // CREATE ORDER
        Order order = new Order(
                LocalDateTime.now(),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                OrderStatusEnum.PENDING,
                orderVerification.getAccount()
        );
//        order = orderRepository.save(order);

        // PROCESS ORDER ITEM SNAPSHOT & PRODUCT QUANTITY & INVENTORY AUDIT
        Order finalOrder = order;
        List<OrderItem> orderitems = itemsChecked.stream().map(item -> {
            final OrderItem orderItem = processOrderItemFromProduct(item.getProduct(), item.getQuantity(), item.getDiscount(), finalOrder);

            inventoryProductServiceContract.processUpdateProductStockDecreasion(item.getProduct(), item.getQuantity());
            inventoryTransactionAuditServiceContract.subtractionOrderInventoryAudit(item.getProduct(), InventoryReferenceType.ORDER, finalOrder.getId(), item.getQuantity());

            finalOrder.setTotalPriceBeforeDiscount(finalOrder.getTotalPriceBeforeDiscount().add(orderItem.getTotalPrice()));
            finalOrder.setTotalPriceAfterDiscount(finalOrder.getTotalPriceAfterDiscount().add(orderItem.getTotalPrice()));

            return orderItem;
        }).toList();
        order.getOrderItems().addAll(orderitems);
        order.setTotalPriceBeforeDiscount(finalOrder.getTotalPriceBeforeDiscount());

        return orderMapper.orderEntityToCompleteWritingResponse(
                processEssentialOrderData(
                        processOrderDiscount(
                                order,
                                request.getDiscounts(),
                                itemsChecked.getFirst().getProduct().getSeller()
                        ),
                        orderVerification.getShipment(),
                        orderVerification.getPayment(),
                        orderVerification.getAddress()
                )
        );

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

        final int allowedSizeImageToUpload = maxImagesOrderStatusTrace - orderStatusTrace.getDocuments().size();
        if (documents != null & !documents.isEmpty()){
            if (documents.size() > allowedSizeImageToUpload) throw new BussinessRequirementInvalidException("The maximum images file can be upload per status trace is "+ maxImagesOrderStatusTrace +". The status trace has already " + orderStatusTrace.getDocuments().size() + " images");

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

    @Transactional
    @Override
    public OrderCancelationResponse cancelOrder(OrderCancelationRequest request) {
        Order order = orderRepository.findByIdForUpdate(request.getOrderId()).orElseThrow(
                () -> new ResourceNotFoundException("Order with id " + request.getOrderId() + " has not found")
        );

        // CHECK WHETHER ORDER CANCELATION AVAILABLE WITH THE CURRENT STATUS ORDER
        if (!allowedOrderCancelationOrderStatus.contains(order.getOrderStatus()))
            throw new BussinessRequirementInvalidException("Current order status does not allowed you to cancel");

        // PROSES PRODUCT QUANTITY
        for (OrderItem orderItem: order.getOrderItems()){
            Optional<Product> product = productRepository.findByIdForUpdate(orderItem.getProductId());
            if (product.isPresent()){
                inventoryProductServiceContract.processUpdateProductStockIncreasion(product.get(), orderItem.getQuantity());
                inventoryTransactionAuditServiceContract.additionOrderInventoryAudit(product.get(), InventoryReferenceType.ORDER_CANCEL, order.getId(), orderItem.getQuantity());
            }
        }

        Map<String, Object> orderProssedStatusTrace = processOrderUpdateStatusTrace(order, OrderStatusEnum.CANCELLED, null, request.getReason(), null);

        OrderCancelationResponse orderCancelationResponse = orderMapper.orderEntityToCancelationResponse((Order) orderProssedStatusTrace.get("order"));
        orderCancelationResponse.setStatusChangeDate(((OrderStatusTrace) orderProssedStatusTrace.get("orderStatusTrace")).getStatusChangeDate());
        orderCancelationResponse.setReason(((OrderStatusTrace) orderProssedStatusTrace.get("orderStatusTrace")).getNotes());

        return orderCancelationResponse;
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

        Specification<Order> spec = OrderSpecification.accountEqual(account);
        if (status != null && !status.isEmpty() && !status.equals("ALL"))
            spec = spec.and(OrderSpecification.orderStatusEqual(OrderStatusEnum.valueOf(status)));

        Page<Order> orders = orderRepository.findAll(spec, pageable);
        Map<String, Order> orderResponse = orderRepository.getAllOrderByIdsIn(
                orders.stream().map(MetadataBaseEntity::getId).toList()
        ).stream().collect(Collectors.toMap(MetadataBaseEntity::getId, Function.identity()));

        return orders.map(order -> orderMapper.orderEntityToBasicResponse(orderResponse.get(order.getId())));
    }

    @Transactional
    @Override
    public OrderPaymentBasicResponse orderPaymentCheckStatus(String paymentId, OrderPaymentCheckStatusRequest request) {
        OrderPayment orderPayment = orderPaymentRepository.findById(paymentId).orElseThrow(
                () -> new ResourceNotFoundException("Order Payment with id " + paymentId + " has not found")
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
    public OrderUpdateStatusResponse orderUpdateStatus(String orderId, OrderUpdateStatusRequest request, List<MultipartFile> documents) {
        Order order = orderRepository.findByIdForUpdate(orderId).orElseThrow(
                () -> new ResourceNotFoundException("Order with id " + orderId + " has not found")
        );

        final OrderStatusEnum newOrderStatus = OrderStatusEnum.valueOf(request.getNewStatus());
        if (order.getOrderStatus().equals(newOrderStatus))
            throw new BussinessRequirementInvalidException("Order status cannot be update into the current order status");
        if (!Objects.requireNonNull(OrderStatusEnum.getStateStatus(order.getOrderStatus())).contains(newOrderStatus))
            throw new BussinessRequirementInvalidException("Order status cannot update from " + order.getOrderStatus() + " to " + newOrderStatus);

        return orderMapper.orderEntityToUpdateStatusResponse(
                (Order) processOrderUpdateStatusTrace(
                        order,
                        newOrderStatus,
                        request.getTraceCode(),
                        request.getNotes(),
                        documents
                ).get("order")
        );
    }

    @PreAuthorize("@orderServiceSecurity.checkForOwnership(#orderId)")
    @Override
    public List<OrderStatusTraceWithDocumentsResponse> viewOrderStatusTraceByOrder(String orderId) {
        final Order order = orderRepository.findById(orderId).orElseThrow(
                () -> new ResourceNotFoundException("Order with id " + " has not found")
        );
        final List<OrderStatusTrace> orderStatusTrace = orderStatusTraceRepository.findByOrderOrderByCreatedAtDesc(order);

        return orderStatusTrace.stream().map(orderMapper::orderStatusEntityToWithDocumentResponse).toList();
    }

    private List<PostCheckAvailabilityProductQuantityResponse> checkAvailabilityQuantityAndDiscountProduct(List<? extends OrderProductAndDiscountProductAvailabilityChecker> products){
        List<PostCheckAvailabilityProductQuantityResponse> items = new ArrayList<>();

        Map<String, Product> tempProductList = productRepository.findAllByIdInForUpdate(
                products.stream().map(OrderProductAndDiscountProductAvailabilityChecker::getProductIdChecker).toList()
        ).stream().collect(Collectors.toMap(Product::getId, Function.identity()));

        if (tempProductList.size() != products.size()){
            throw new ResourceNotFoundException("There are one or more product in your order currently unavailable");
        }

        List<String> explicitProductDiscountIdList = products.stream().map(OrderProductAndDiscountProductAvailabilityChecker::getDiscountIdChecker)
                .filter(Objects::nonNull)
                .filter(id -> !id.isEmpty())
                .toList();
        Map<String, Discount> tempDiscountAddedList = discountRepository.findAllByIdIn(
                explicitProductDiscountIdList
        ).stream().collect(Collectors.toMap(MetadataBaseEntity::getId, Function.identity()));

        Map<Account, Discount> discountDefaultBySeller = discountRepository.getAllDefaultProductDiscountBySellerIn(
                tempProductList
                        .values()
                        .stream().map(Product::getSeller)
                        .collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(Discount::getSeller, Function.identity()));

        for (OrderProductAndDiscountProductAvailabilityChecker product: products){
            Product tempProduct = tempProductList.get(product.getProductIdChecker());
            BigDecimal tempQuantity = product.getQuantityChecker();

            Discount tempDiscount;

            if (tempProduct.getStatus().equals(ProductStatusEnum.DEACTIVATED))
                throw new ResourceUniqueException("Product with id " + tempProduct.getId() + " has been deactivated");
            if (tempProduct.getStock().compareTo(tempQuantity) < 0)
                throw new ResourceNotFoundException("Product stock with id " + tempProduct.getId() + " has not met the quantity requirement");

            if (product.getDiscountIdChecker() != null && !product.getDiscountIdChecker().isEmpty()){
                tempDiscount = tempDiscountAddedList.get(product.getDiscountIdChecker());
                if (tempDiscount == null) throw new ResourceNotFoundException("Discount with id " + product.getDiscountIdChecker() + " has not found");
                if (!tempDiscount.getAllowedProducts().contains(tempProduct)) throw new BussinessRequirementInvalidException("Discount with id " + product.getDiscountIdChecker() + " is not allowed to be apply to this product");
            } else {
                tempDiscount = discountDefaultBySeller.get(tempProduct.getSeller());
                if (tempDiscount != null && !tempDiscount.getAllowedProducts().contains(tempProduct))
                    tempDiscount = null;
            }

            tempDiscount = discountServiceContract.checkValidityDiscount(tempDiscount, tempProduct.getUnitPrice().multiply(tempQuantity), product.getDiscountIdChecker());

            items.add(new PostCheckAvailabilityProductQuantityResponse(
                    tempProduct,
                    tempQuantity,
                    tempDiscount
            ));
        }

        return items;
    }

    @PreAuthorize("@accountAddressServiceSecurity.checkForOwnership(#addressId)")
    private <T> OrderVerificationDataResponse orderVerificationEssentialsData(String shipmentId, String addressId, String paymentId){
        final Account account = accountRepository.getAccountAndProfileById(authUtils.getActiveAccountId());
        final Shipment shipment = shipmentRepository.findById(shipmentId).orElseThrow(
                () -> new ResourceNotFoundException("Shipment with id " + shipmentId + " has not found")
        );
        final Address address = addressId != null ? addressRepository.findById(addressId).orElseThrow(
                () -> new ResourceNotFoundException("Address with id " + addressId + " has not found")
        ) : addressRepository.findByAccountAndIsDefaultTrue(account).orElseThrow(
                () -> new ResourceNotFoundException("You don't have default address to process the order")
        );

        final Payment payment = paymentRepository.findById(paymentId).orElseThrow(
                () -> new ResourceNotFoundException("Payment with id " + paymentId + " has not found")
        );

        return new OrderVerificationDataResponse(
                account, shipment, address, payment
        );
    }

    private OrderItem processOrderItemFromProduct(Product product, BigDecimal quantity, Discount discount, Order order){
        ProductCalculatedDiscountResponse calculatedDiscountResponse = discountServiceContract.calculateProductDiscount(
                product,
                discount
        );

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
        tempOrderItem.setPercentageDiscountMaxAmount(calculatedDiscountResponse.getDiscount() != null ? calculatedDiscountResponse.getDiscount().getPercentageDiscountMaxAmount() : null);
        tempOrderItem.setQuantity(quantity);
        tempOrderItem.setTotalPrice(tempTotalPriceItem);
        tempOrderItem.setOrder(order);

        return tempOrderItem;
    }

    private Order processEssentialOrderData(Order order, Shipment shipment, Payment payment, Address address){

        OrderShipment orderShipment = orderMapper.orderShipmentAndAddressToEntity(shipment, address);
        orderShipment.setOrder(order);
        order.setOrderShipment(orderShipment);

        OrderPayment orderPayment = orderMapper.paymentToOrderPaymentEntity(payment);
        orderPayment.setAttemptCounter(1);
        orderPayment.setPaymentStatus(OrderPaymentStatusEnum.PENDING);
        orderPayment.setPaymentExpired(LocalDateTime.now().plusHours(paymentExpirationTime));
        orderPayment.setPaymentAmount(BigDecimal.ZERO);
        orderPayment.setOrder(order);
        order.getOrderPayments().add(orderPayment);

        return orderRepository.save(order);
    }

    private Order processOrderDiscount(Order order, Set<String> discounts, Account seller){
        if (discounts != null && !discounts.isEmpty()){
            List<Discount> discountsOrder = discountRepository.getDiscountTransactions(discounts);

            OrderCalculatedDiscountResponse orderCalculatedDiscountResponse = discountServiceContract.calculateOrderDiscount(order, discountsOrder, false);
            order.setTotalPriceAfterDiscount(orderCalculatedDiscountResponse.getOrder().getTotalPriceAfterDiscount());
            order.getOrderDiscounts().addAll(orderCalculatedDiscountResponse.getDiscounts());
        } else {
            try {
                OrderCalculatedDiscountResponse orderCalculatedDiscountResponse = discountServiceContract.calculateOrderDiscount(order, List.of(discountRepository.findBySellerAndIsDefaultAndType(seller, true, DiscountTypeEnum.TRANSACTION).orElseThrow()), true);
                order.setTotalPriceAfterDiscount(orderCalculatedDiscountResponse.getOrder().getTotalPriceAfterDiscount());
                order.getOrderDiscounts().addAll(orderCalculatedDiscountResponse.getDiscounts());
            } catch (Exception ignored){}
        }

        return order;
    }

    private Map<String, Object> processOrderUpdateStatusTrace(
            Order order,
            OrderStatusEnum newStatus,
            String traceCode,
            String notes,
            List<MultipartFile> documents
    ){
        boolean uploadWithDocument = false;
        if (documents != null && !documents.isEmpty()){
            if (documents.size() > maxImagesOrderStatusTrace) throw new BussinessRequirementInvalidException("The maximum images file can be upload per update status trace is " + maxImagesOrderStatusTrace);

            uploadWithDocument = true;
        }

        OrderStatusTrace orderStatusTrace = new OrderStatusTrace(
                traceCode,
                notes,
                order.getOrderStatus(),
                newStatus,
                LocalDateTime.now(),
                order
        );

        orderStatusTrace = orderStatusTraceRepository.save(orderStatusTrace);

        if (uploadWithDocument){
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

        order.setOrderStatus(newStatus);
        order.getStatusTraces().add(orderStatusTrace);

        return Map.of(
                "order", order,
                "orderStatusTrace", orderStatusTrace
        );
    }
}
