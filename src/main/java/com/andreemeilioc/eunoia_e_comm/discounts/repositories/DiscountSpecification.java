package com.andreemeilioc.eunoia_e_comm.discounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.DiscountTypeEnum;
import org.springframework.data.jpa.domain.Specification;

public class DiscountSpecification {
    public static Specification<Discount> sellerEqual(Account account){
        return (root, query, criteriaBuilder) -> {
            if (account == null) return null;

            return criteriaBuilder.equal(
                    root.get("seller"),
                    account
            );
        };
    }

    public static Specification<Discount> discountTypeEqual(DiscountTypeEnum type){
        return (root, query, criteriaBuilder) -> {
            if (type == null || type.name().isEmpty()) return null;

            return criteriaBuilder.equal(
                    root.get("type"),
                    type
            );
        };
    }
}
