package com.andreemeilioc.eunoia_e_comm.discounts.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.RoleNameEnum;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountRepository;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.BussinessRequirementInvalidException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.discounts.mappers.DiscountMapper;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.requests.DiscountProductAddedRequest;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.requests.DiscountProductAddedTypeEnum;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.requests.DiscountWritingRequest;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses.DiscountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses.DiscountWithAllowedProductResponse;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.DiscountTypeEnum;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.DiscountValueTypeEnum;
import com.andreemeilioc.eunoia_e_comm.discounts.repositories.DiscountRepository;
import com.andreemeilioc.eunoia_e_comm.discounts.services.contract.DiscountServiceContract;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses.OrderCalculatedDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.Order;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.OrderDiscount;
import com.andreemeilioc.eunoia_e_comm.orders.repositories.OrderDiscountRepository;
import com.andreemeilioc.eunoia_e_comm.products.mappers.ProductMapper;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductCalculatedDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductWithDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class DiscountServiceImpl implements DiscountServiceContract {

    @Autowired
    private DiscountRepository discountRepository;
    @Autowired
    private OrderDiscountRepository orderDiscountRepository;
    @Autowired
    private DiscountMapper discountMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private AuthUtils authUtils;

    @Transactional
    @Override
    public DiscountWithAllowedProductResponse createDiscount(DiscountWritingRequest request) {
        final Account account = authUtils.getActiveAccount();
        if (account.getAccountRoles().stream().noneMatch(role -> role.getRoleName().equals(RoleNameEnum.ROLE_SELLER)))
            throw new BussinessRequirementInvalidException("You are forbidden to do this service");

        Discount discount = discountMapper.discountWritingRequestToEntity(request);
        discount.setSeller(account);

        System.out.println(discount.getIsDefault());

        Optional<Discount> discountDefault = null;
        if (discount.getIsDefault() != null && discount.getIsDefault()) {
            discountDefault = discountRepository.findBySellerAndIsDefaultAndType(account, true, discount.getType());
            discountDefault.ifPresent(value -> value.setIsDefault(false));
        } else if (!discountRepository.existsBySellerAndType(account, discount.getType())) {
            discount.setIsDefault(true);
        } else {
            discount.setIsDefault(false);
        }

        // PROCESS PRODUCT ALLOWED
        processDiscountProductAdded(account, discount, request.getProductsAdded().getProductAddedType(), request.getProductsAdded().getProducts());

        return discountMapper.discountEntityToWithAllowedProductResponse(discountRepository.save(discount));
    }

    @Override
    public Page<DiscountBasicResponse> getAllDiscount(Integer page, Integer size, String sortBy, String sortOrder) {
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        final Page<Discount> discounts = discountRepository.findAll(pageable);

        return discounts.map(discount -> discountMapper.discountEntityToBasicResponse(discount));
    }

    @Override
    public Page<DiscountBasicResponse> getAllDiscountByAccount(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder,
            String sellerId
    ) {
        final Account account = accountRepository.getReferenceById(sellerId);
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        final Page<Discount> discounts = discountRepository.findAllBySeller(pageable, account);

        return discounts.map(discount -> discountMapper.discountEntityToBasicResponse(discount));
    }

    @Override
    public Page<DiscountBasicResponse> getAllDiscountBySellerAndType(String sellerId, String discountType, Integer page, Integer size, String sortBy, String sortOrder) {
        final Account seller = accountRepository.getReferenceById(sellerId);

        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        Page<Discount> discounts = discountRepository.findAllBySellerAndType(pageable, seller, DiscountTypeEnum.valueOf(discountType));

        return discounts.map(discount -> discountMapper.discountEntityToBasicResponse(discount));
    }

    @Override
    public DiscountWithAllowedProductResponse getDetailDiscount(String discountId) {
        return discountMapper.discountEntityToWithAllowedProductResponse(
                discountRepository.findById(discountId).orElseThrow(
                        () -> new ResourceNotFoundException("The discount with id " + discountId + " has not been found")
                )
        );
    }

    @Transactional
    @Override
    public DiscountBasicResponse updateDiscount(DiscountWritingRequest request, String discountId) {
        final Account account = authUtils.getActiveAccount();
        if (account.getAccountRoles().stream().noneMatch(role -> role.getRoleName().equals(RoleNameEnum.ROLE_SELLER)))
            throw new BussinessRequirementInvalidException("You are forbidden to do this service");

        Discount discount = discountRepository.findById(discountId).orElseThrow(
                () -> new ResourceNotFoundException("The discount with id " + discountId + " has not been found")
        );
        if (!discount.getSeller().equals(account))
            throw new BussinessRequirementInvalidException("You are forbidden to do this service");

        Optional<Discount> discountDefault = null;
        if (discount.getIsDefault() != null && discount.getIsDefault()) {
            discountDefault = discountRepository.findBySellerAndIsDefaultAndType(account, true, discount.getType());
            discountDefault.ifPresent(value -> value.setIsDefault(false));
        } else if (!discountRepository.existsBySellerAndType(account, discount.getType())) {
            discount.setIsDefault(true);
        } else {
            discount.setIsDefault(false);
        }

        discount.setDiscountName(request.getDiscountName());
        discount.setDiscountValue(request.getDiscountValue());
        discount.setDiscountValueType(DiscountValueTypeEnum.valueOf(request.getDiscountValueType()));
        discount.setPercentageDiscountMaxAmount(request.getPercentageDiscountMaxAmount());
        discount.setDescription(request.getDescription());
        discount.setStartDate(request.getStartDate());
        discount.setEndDate(request.getEndDate());
        discount.setMinimumPurchase(request.getMinimumPurchase());
        discount.setType(DiscountTypeEnum.valueOf(request.getType()));

        return discountMapper.discountEntityToBasicResponse(discount);
    }

    @Transactional
    @Override
    public Boolean deleteDiscount(String discountId) {
        final Account account = authUtils.getActiveAccount();
        Discount discount = discountRepository.findById(discountId).orElseThrow(
                () -> new ResourceNotFoundException("The discount with id " + discountId + " has not been found")
        );
        if (!discount.getSeller().equals(account))
            throw new BussinessRequirementInvalidException("You are forbidden to do this service");

        discountRepository.updateDiscountToNull(discount);
        discount.getAllowedProducts().clear();
        discountRepository.delete(discount);

        return true;
    }

    @Override
    public Discount checkForAvailabilityProductDiscount(String discountId, Product product, BigDecimal quantity) {
        Discount discount;
        // CHECK FOR AVAILABLE AND DEFAULT PRODUCT DISCOUNT
        if (discountId != null && !discountId.isEmpty()){
            discount = discountRepository.findById(discountId).orElseThrow(
                    () -> new ResourceNotFoundException("Discount with id " + discountId + " has not found")
            );

            if (!discountRepository.existsByIdAndAllowedProductsContains(discount.getId(), product))
                throw new BussinessRequirementInvalidException("Discount with id " + discount.getId() + " is not allowed to be apply to this product");
        } else {
            discount = discountRepository.findBySellerAndIsDefaultAndTypeAndAllowedProductsContains(
                    product.getSeller(),
                    true,
                    DiscountTypeEnum.PRODUCT,
                    product
            );
        }

        discount = checkValidityDiscount(discount, product.getUnitPrice().multiply(quantity), discountId);
        return discount;
    }

    @Override
    public ProductCalculatedDiscountResponse calculateProductDiscount(Product product, Discount discount) {
        ProductWithDiscountResponse productResponse = productMapper.productEntityToWithDiscountResponse(product);
        DiscountBasicResponse discountResponse = null;

        if (discount != null){
            discountResponse = discountMapper.discountEntityToBasicResponse(discount);
            productResponse.setProductUnitPriceAfterDiscount(processCalculateDiscount(productResponse.getProductUnitPriceBeforeDiscount(), discount));
        } else {
            productResponse.setProductUnitPriceAfterDiscount(productResponse.getProductUnitPriceBeforeDiscount());
        }

        return new ProductCalculatedDiscountResponse(
                productResponse,
                discountResponse
        );
    }

    @Override
    public OrderCalculatedDiscountResponse calculateOrderDiscount(Order order, List<Discount> discounts, boolean isDefault) {
        List<OrderDiscount> tempDiscounts = new ArrayList<>();

        BigDecimal totalPrice = order.getTotalPriceBeforeDiscount();
        System.out.println(discounts.size());
        for (Discount discount : discounts){
            discount = checkValidityDiscount(discount, totalPrice, isDefault ? null : discount.getId());
            if (discount == null) continue;

            OrderDiscount tempOrderDiscount = new OrderDiscount();
            tempOrderDiscount.setDiscountName(discount.getDiscountName());
            tempOrderDiscount.setDiscountValue(discount.getDiscountValue());
            tempOrderDiscount.setDiscountValueType(discount.getDiscountValueType());
            tempOrderDiscount.setPercentageDiscountMaxAmount(discount.getPercentageDiscountMaxAmount());

            tempOrderDiscount.setOrder(order);

            BigDecimal calculatedDiscount = processCalculateDiscount(totalPrice, discount);
            System.out.println(calculatedDiscount);
            if (calculatedDiscount.compareTo(BigDecimal.ZERO) < 0){
                totalPrice = BigDecimal.ZERO;
                break;
            } else {
                totalPrice = calculatedDiscount;
            }

            tempDiscounts.add(tempOrderDiscount);
        }
        System.out.println(totalPrice);
        order.setTotalPriceAfterDiscount(totalPrice);

        return new OrderCalculatedDiscountResponse(
                order,
                tempDiscounts
        );
    }

    @Transactional
    @Override
    public DiscountWithAllowedProductResponse updateProductAllowedDiscount(DiscountProductAddedRequest request, String discountId) {
        final Account seller = authUtils.getActiveAccount();
        Discount discount = discountRepository.findById(discountId).orElseThrow(
                () -> new ResourceNotFoundException("Discount with id " + discountId + " has not found")
        );
        if (!discount.getSeller().equals(seller)) throw new BussinessRequirementInvalidException("You are forbidden to update this discount");

        discount = processDiscountProductAdded(seller, discount, request.getProductAddedType(), request.getProducts());

        return discountMapper.discountEntityToWithAllowedProductResponse(discount);
    }

    private BigDecimal processCalculateDiscount(BigDecimal beforeDiscount, Discount discount){
        BigDecimal newPrice = beforeDiscount;
        if (discount.getDiscountValueType().equals(DiscountValueTypeEnum.PERCENTAGE)){
            BigDecimal discountAmount = beforeDiscount
                    .multiply(
                            BigDecimal.valueOf(discount.getDiscountValue()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_DOWN)
                    );
            System.out.println(discountAmount);

            if (
                    discount.getPercentageDiscountMaxAmount() != null
                    && discount.getPercentageDiscountMaxAmount().compareTo(BigDecimal.ZERO) > 0
                    && discount.getPercentageDiscountMaxAmount().compareTo(discountAmount) < 0

            ){
                newPrice = beforeDiscount
                        .subtract(
                                discount.getPercentageDiscountMaxAmount()
                        ).setScale(2, RoundingMode.HALF_UP);
            } else {
                newPrice = beforeDiscount
                        .subtract(
                                discountAmount
                        ).setScale(2, RoundingMode.HALF_UP);

                System.out.println(newPrice);
            }
        } else {
            newPrice = beforeDiscount
                    .subtract(BigDecimal.valueOf(discount.getDiscountValue()))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        System.out.println(newPrice);

        return newPrice;
    }

    @Transactional
    private Discount processDiscountProductAdded(
            Account seller,
            Discount discount,
            String type,
            List<String> productIds
    ){
        try {
            discount.getAllowedProducts().clear();

            final DiscountProductAddedTypeEnum productAddedType = DiscountProductAddedTypeEnum.valueOf(type);
            if (!productAddedType.equals(DiscountProductAddedTypeEnum.NONE) && discount.getType().equals(DiscountTypeEnum.PRODUCT)) {
                Set<Product> products = Collections.emptySet();
                if (productAddedType.equals(DiscountProductAddedTypeEnum.ALL)) {
                    products = productRepository.findAllBySeller(seller);
                } else if (productAddedType.equals(DiscountProductAddedTypeEnum.INCLUDE)) {
                    products = productRepository.findAllBySellerAndIdIn(seller, productIds);
                } else if (productAddedType.equals(DiscountProductAddedTypeEnum.EXCLUDE)) {
                    products = productRepository.findAllBySellerAndIdNotIn(seller, productIds);
                }

                discount.setAllowedProducts(products);
            }

            return discount;
        } catch (Exception ignored) {
            return null;
        }
    }

    private Discount getNullOrThrowErrorIfIdRequested(String discountId, String message){
        if (discountId != null && !discountId.isEmpty())
            throw new BussinessRequirementInvalidException(message);

        return null;
    }

    private Discount checkValidityDiscount(Discount discount, BigDecimal totalPurchase, String explicitId){
        // CHECK FOR MINIMUM PURCHASE PRODUCT
        if (
                discount != null
                        && discount.getMinimumPurchase() != null
                        && discount.getMinimumPurchase().compareTo(totalPurchase) > 0
        ){
            discount = getNullOrThrowErrorIfIdRequested(explicitId, "Discount with id " + explicitId + " has not met the minimum purchase requirement");
        }

        // CHECK FOR DATE VALID DISCOUNT
        if (
                discount != null
                        && !(LocalDateTime.now().isAfter(discount.getStartDate())
                        && LocalDateTime.now().isBefore(discount.getEndDate()))
        ){
            discount = getNullOrThrowErrorIfIdRequested(explicitId, "Discount with id " + explicitId + " has expired");
        }

        return discount;
    }
}
