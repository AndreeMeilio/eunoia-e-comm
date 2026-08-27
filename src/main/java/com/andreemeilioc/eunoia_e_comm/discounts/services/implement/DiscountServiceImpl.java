package com.andreemeilioc.eunoia_e_comm.discounts.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountRepository;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.discounts.mappers.DiscountMapper;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.requests.DiscountWritingRequest;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses.DiscountBasicResponse;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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
    private AuthUtils authUtils;

    @Transactional
    @Override
    public DiscountBasicResponse createDiscount(DiscountWritingRequest request) {
        final Account account = authUtils.getActiveAccount();

        Discount discount = discountMapper.discountWritingRequestToEntity(request);
        discount.setSeller(account);

        Optional<Discount> discountDefault = discountRepository.findBySellerAndIsDefault(account, true);

        if (request.getIsDefault() != null && request.getIsDefault()){
            discountDefault.ifPresent(value -> value.setIsDefault(false));
        }

        return discountMapper.discountEntityToBasicResponse(discountRepository.save(discount));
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
        final Account account = accountRepository.findById(sellerId).orElseThrow(
                () -> new ResourceNotFoundException("Seller with id " + sellerId + " has not found")
        );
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
        final Account seller = accountRepository.findById(sellerId).orElseThrow(
                () -> new ResourceNotFoundException("Seller with id " + sellerId + " has not found")
        );

        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        Page<Discount> discounts = discountRepository.findAllBySellerAndType(pageable, seller, DiscountTypeEnum.valueOf(discountType));

        return discounts.map(discount -> discountMapper.discountEntityToBasicResponse(discount));
    }

    @Override
    public DiscountBasicResponse getDetailDiscount(String discountId) {
        return discountMapper.discountEntityToBasicResponse(
                discountRepository.findById(discountId).orElseThrow(
                        () -> new ResourceNotFoundException("The discount with id " + discountId + " has not been found")
                )
        );
    }

    @Transactional
    @Override
    public DiscountBasicResponse updateDiscount(DiscountWritingRequest request, String discountId) {
        final Account account = authUtils.getActiveAccount();
        Discount discount = discountRepository.findById(discountId).orElseThrow(
                () -> new ResourceNotFoundException("The discount with id " + discountId + " has not been found")
        );

        Optional<Discount> discountDefault = discountRepository.findBySellerAndIsDefault(account, true);

        if (request.getIsDefault() != null && request.getIsDefault() && discountDefault.isPresent() && !discountDefault.get().equals(discount)){
            discountDefault.ifPresent(value -> value.setIsDefault(false));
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
        discount.setIsDefault(request.getIsDefault());

        return discountMapper.discountEntityToBasicResponse(discount);
    }

    @Override
    public Boolean deleteDiscount(String discountId) {
        Discount discount = discountRepository.findById(discountId).orElseThrow(
                () -> new ResourceNotFoundException("The discount with id " + discountId + " has not been found")
        );

        discountRepository.delete(discount);

        return true;
    }

    @Override
    public Discount checkForAvailabilityDiscount(String discountId, Product product, BigDecimal quantity) {
        Discount discount = null;
        if (discountId != null && !discountId.isEmpty()){
            try {
                discount = discountRepository.findById(discountId).orElseThrow();
            } catch (Exception ignored){
                try {
                    discount = discountRepository.findBySellerAndIsDefault(
                            product.getSeller(),
                            true
                    ).orElseThrow();
                } catch (Exception ignoredAgain){}
            }
        } else {
            try {
                discount = discountRepository.findBySellerAndIsDefault(
                        product.getSeller(),
                        true
                ).orElseThrow();
            } catch (Exception ignoredAgain){}
        }

        if (
                discount != null
                && discount.getMinimumPurchase() != null
                && discount.getMinimumPurchase().compareTo(product.getUnitPrice().multiply(quantity)) > 0
        ){
            discount = null;
        }

        if (
                discount != null
                && !(LocalDateTime.now().isAfter(discount.getStartDate())
                && LocalDateTime.now().isBefore(discount.getEndDate()))
        ){
            discount = null;
        }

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
    public OrderCalculatedDiscountResponse calculateOrderDiscount(Order order, Set<Discount> discounts) {
        List<OrderDiscount> tempDiscounts = new ArrayList<>();

        BigDecimal totalPrice = order.getTotalPriceBeforeDiscount();

        for (Discount discount : discounts){
            OrderDiscount tempOrderDiscount = new OrderDiscount();
            tempOrderDiscount.setDiscountName(discount.getDiscountName());
            tempOrderDiscount.setDiscountValue(discount.getDiscountValue());
            tempOrderDiscount.setDiscountValueType(discount.getDiscountValueType());
            tempOrderDiscount.setOrder(order);

            if (processCalculateDiscount(totalPrice, discount).compareTo(BigDecimal.ZERO) < 0){
                totalPrice = BigDecimal.ZERO;
                break;
            } else {
                totalPrice = processCalculateDiscount(totalPrice, discount);
            }

            tempDiscounts.add(tempOrderDiscount);
        }

        order.setTotalPriceAfterDiscount(totalPrice);

        return new OrderCalculatedDiscountResponse(
                order,
                tempDiscounts
        );
    }

    private BigDecimal processCalculateDiscount(BigDecimal beforeDiscount, Discount discount){
        BigDecimal newPrice;
        if (discount.getDiscountValueType().equals(DiscountValueTypeEnum.PERCENTAGE)){
            BigDecimal discountAmount = beforeDiscount
                    .multiply(
                            BigDecimal.valueOf(discount.getDiscountValue()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_DOWN)
                    );

            if (discount.getPercentageDiscountMaxAmount() != null && discount.getPercentageDiscountMaxAmount().compareTo(discountAmount) < 0){
                newPrice = beforeDiscount
                        .subtract(
                                discount.getPercentageDiscountMaxAmount()
                        ).setScale(2, RoundingMode.HALF_UP);
            } else {
                newPrice = beforeDiscount
                        .subtract(
                                discountAmount
                        ).setScale(2, RoundingMode.HALF_UP);
            }
        } else {
            newPrice = beforeDiscount
                    .subtract(BigDecimal.valueOf(discount.getDiscountValue()))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        return newPrice;
    }
}
