package com.andreemeilioc.eunoia_e_comm.products.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.ProductStatusEnum;
import org.springframework.data.jpa.domain.Specification;

import java.beans.Expression;

public class ProductSpecification {
    public static Specification<Product> productCategoryName(String categoryName){
        return (root, query, criteriaBuilder) -> {
            if (categoryName == null || categoryName.isEmpty()) return null;

            return criteriaBuilder.equal(
                    root.get("category").get("categoryName"),
                    categoryName
            );
        };
    }

    public static Specification<Product> productSearchProductName(String key){
        return (root, query, criteriaBuilder) -> {
            if (key == null || key.isEmpty()) return null;

            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("productName")), "%" + key.toLowerCase() + "%"
            );
        };
    }

    public static Specification<Product> productBySeller(Account seller){
        return (root, query, criteriaBuilder) -> {
            if (seller == null) return null;

            return criteriaBuilder.equal(
                    root.get("seller"),
                    seller
            );
        };
    }

    public static Specification<Product> statusActivationProduct(ProductStatusEnum status){
        return (root, query, criteriaBuilder) -> {
            if (status == null) return null;

            return criteriaBuilder.equal(
                    root.get("status"),
                    status
            );
        };
    }
}
