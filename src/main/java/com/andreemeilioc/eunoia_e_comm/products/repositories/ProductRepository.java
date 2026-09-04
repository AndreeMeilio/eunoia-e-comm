package com.andreemeilioc.eunoia_e_comm.products.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Category;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface ProductRepository extends JpaRepository<Product, String>, JpaSpecificationExecutor<Product> {
    Set<Product> findAllBySeller(Account seller);
    Set<Product> findAllBySellerAndIdIn(Account seller, List<String> productIds);
    Set<Product> findAllBySellerAndIdNotIn(Account seller, List<String> productIds);

    boolean existsByCategory(Category category);
}
