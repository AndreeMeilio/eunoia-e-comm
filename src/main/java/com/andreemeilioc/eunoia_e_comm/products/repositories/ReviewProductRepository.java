package com.andreemeilioc.eunoia_e_comm.products.repositories;

import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.ReviewProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReviewProductRepository extends JpaRepository<ReviewProduct, String> {
    Page<ReviewProduct> findAllByProduct(Pageable pageable, Product product);
}
