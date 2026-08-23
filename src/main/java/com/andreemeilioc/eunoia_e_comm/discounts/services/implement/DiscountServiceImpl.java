package com.andreemeilioc.eunoia_e_comm.discounts.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Role;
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
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class DiscountServiceImpl implements DiscountServiceContract {

    @Autowired
    private DiscountRepository discountRepository;
    @Autowired
    private DiscountMapper discountMapper;
    @Autowired
    private AuthUtils authUtils;

    @Override
    public DiscountBasicResponse createDiscount(DiscountWritingRequest request) {
        final Account account = authUtils.getActiveAccount();

        Discount discount = discountMapper.discountWritingRequestToEntity(request);
        discount.setAccount(account);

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

        final Page<Discount> discounts = discountRepository.findAllByAccount(pageable, account);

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
        Discount discount = discountRepository.findById(discountId).orElseThrow(
                () -> new ResourceNotFoundException("The discount with id " + discountId + " has not been found")
        );
        discount.setDiscountName(request.getDiscountName());
        discount.setDiscountValue(request.getDiscountValue());
        discount.setDiscountValueType(DiscountValueTypeEnum.valueOf(request.getDiscountValueType()));
        discount.setDescription(request.getDescription());
        discount.setStartDate(request.getStartDate());
        discount.setEndDate(request.getEndDate());
        discount.setMinimumPurchase(request.getMinimumPurchase());
        discount.setType(DiscountTypeEnum.valueOf(request.getType()));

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
}
