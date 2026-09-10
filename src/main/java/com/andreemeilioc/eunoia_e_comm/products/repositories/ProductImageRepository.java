package com.andreemeilioc.eunoia_e_comm.products.repositories;

import com.andreemeilioc.eunoia_e_comm.products.models.entities.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, String> {
    boolean existsByIdAndProductAccountId(String id, String accountId);
}
