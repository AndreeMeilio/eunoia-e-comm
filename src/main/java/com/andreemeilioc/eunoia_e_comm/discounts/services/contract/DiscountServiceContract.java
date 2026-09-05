package com.andreemeilioc.eunoia_e_comm.discounts.services.contract;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.requests.DiscountProductAddedRequest;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.requests.DiscountWritingRequest;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses.DiscountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.discounts.models.dtos.responses.DiscountWithAllowedProductResponse;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import com.andreemeilioc.eunoia_e_comm.orders.models.dtos.responses.OrderCalculatedDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.Order;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductCalculatedDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.ProductWithDiscountResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public interface DiscountServiceContract {
    DiscountWithAllowedProductResponse createDiscount(DiscountWritingRequest request);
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
            String sortOrder,
            String sellerId
    );
    Page<DiscountBasicResponse> getAllDiscountBySellerAndType(
            String sellerId,
            String discountType,
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    );
    DiscountWithAllowedProductResponse getDetailDiscount(String discountId);
    DiscountBasicResponse updateDiscount(DiscountWritingRequest request, String discountId);
    Boolean deleteDiscount(String discountId);
    Discount checkForAvailabilityProductDiscount(String discountId, Product product, BigDecimal quantity);
    ProductCalculatedDiscountResponse calculateProductDiscount(Product product, Discount discount);
    OrderCalculatedDiscountResponse calculateOrderDiscount(Order order, List<Discount> discounts, boolean isDefault);
    DiscountWithAllowedProductResponse updateProductAllowedDiscount(DiscountProductAddedRequest request, String discountId);


}
