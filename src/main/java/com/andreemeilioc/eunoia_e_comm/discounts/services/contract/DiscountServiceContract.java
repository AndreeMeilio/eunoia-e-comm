package com.andreemeilioc.eunoia_e_comm.discounts.services.contract;

import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.requests.DiscountWritingRequest;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses.DiscountBasicResponse;
import org.springframework.data.domain.Page;

public interface DiscountServiceContract {
    DiscountBasicResponse createDiscount(DiscountWritingRequest request);
    Page<DiscountBasicResponse> getAllDiscount(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    );
    Page<DiscountBasicResponse> getAllDiscountByAccount(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    );
    DiscountBasicResponse getDetailDiscount(String discountId);
    DiscountBasicResponse updateDiscount(DiscountWritingRequest request, String discountId);
    Boolean deleteDiscount(String discountId);
}
