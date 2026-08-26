package com.andreemeilioc.eunoia_e_comm.discounts.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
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
import java.util.Optional;

@Service
public class DiscountServiceImpl implements DiscountServiceContract {

    @Autowired
    private DiscountRepository discountRepository;
    @Autowired
    private DiscountMapper discountMapper;
    @Autowired
    private ProductMapper productMapper;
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
            String sortOrder
    ) {
        final Account account = authUtils.getActiveAccount();
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        final Page<Discount> discounts = discountRepository.findAllBySeller(pageable, account);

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
    public ProductCalculatedDiscountResponse calculateProductDiscount(Product product, Discount discount) {
        ProductWithDiscountResponse productResponse = productMapper.productEntityToWithDiscountResponse(product);
        DiscountBasicResponse discountResponse = null;

        if (discount != null){
            System.out.println("ADA DISCOUNT");
            discountResponse = discountMapper.discountEntityToBasicResponse(discount);

            BigDecimal newPrice;
            if (discount.getDiscountValueType().equals(DiscountValueTypeEnum.PERCENTAGE)){
                System.out.println("DISCOUNT PERCENTAGE " + discount.getDiscountValue());
                BigDecimal discountAmount = productResponse.getProductUnitPriceBeforeDiscount()
                        .multiply(
                                BigDecimal.valueOf(discount.getDiscountValue()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_DOWN)
                        );

                System.out.println("PRODUCT BEFORE DISCOUNT " + productResponse.getProductUnitPriceBeforeDiscount());
                System.out.println("DISCOUNT VALUE " + BigDecimal.valueOf(discount.getDiscountValue()).divide(BigDecimal.valueOf(100), RoundingMode.HALF_DOWN).setScale(2, RoundingMode.HALF_DOWN));
                System.out.println("DISCOUNT CALCULATED AMOUNT " + discountAmount);
                System.out.println("DISCOUNT MAX AMOUNT " + discount.getPercentageDiscountMaxAmount());

                if (discount.getPercentageDiscountMaxAmount() != null && discount.getPercentageDiscountMaxAmount().compareTo(discountAmount) < 0){
                    System.out.println("DISCOUNT PERCENTAGE MAX");
                    newPrice = productResponse
                            .getProductUnitPriceBeforeDiscount()
                            .subtract(
                                    discount.getPercentageDiscountMaxAmount()
                            ).setScale(2, RoundingMode.HALF_UP);
                } else {
                    System.out.println("DISCOUNT PERCENTAGE NOT MAX");
                    newPrice = productResponse
                            .getProductUnitPriceBeforeDiscount()
                            .subtract(
                                    discountAmount
                            ).setScale(2, RoundingMode.HALF_UP);
                }
            } else {
                System.out.println("TIDAK ADA DISCOUNT");

                newPrice = productResponse
                        .getProductUnitPriceBeforeDiscount()
                        .subtract(BigDecimal.valueOf(discountResponse.getDiscountValue()))
                        .setScale(2, RoundingMode.HALF_UP);
            }

            productResponse.setProductUnitPriceAfterDiscount(newPrice);
        } else {
            System.out.println("TIDAK ADA DISCOUNT");
            productResponse.setProductUnitPriceAfterDiscount(productResponse.getProductUnitPriceBeforeDiscount());
        }

        return new ProductCalculatedDiscountResponse(
                productResponse,
                discountResponse
        );
    }
}
