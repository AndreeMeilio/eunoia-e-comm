package com.andreemeilioc.eunoia_e_comm.products.repositories;

import com.andreemeilioc.eunoia_e_comm.products.models.entities.Category;
import org.springframework.data.jpa.domain.Specification;

public class CategorySpecification {
    public static Specification<Category> searchCategory(String key){
        return (root, query, criteriaBuilder) -> {
            if (key == null || key.isEmpty()) return null;

            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("categoryName")),
                    "%" + key.toLowerCase() + "%"
            );
        };
    }
}
