package com.andreemeilioc.eunoia_e_comm.wishlists.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.wishlists.models.entities.Wishlist;
import org.springframework.data.jpa.domain.Specification;

public class WishlistSpecification {
    public static Specification<Wishlist> accountEquals(Account account
    ) {
        return (root, query, criteriaBuilder) -> {
            if (account == null) return null;

            return criteriaBuilder.equal(root.get("account"), account);
        };
    }
}
