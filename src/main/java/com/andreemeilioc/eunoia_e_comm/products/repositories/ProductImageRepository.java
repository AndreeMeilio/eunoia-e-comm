package com.andreemeilioc.eunoia_e_comm.products.repositories;

import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.ProductImage;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, String> {
    boolean existsByIdAndProductSellerId(String id, String accountId);

    @Query("""
        select pi from ProductImage pi
        where pi.product in :products
    """)
    Set<ProductImage> findAllImagesProductByProduct(@Param("products") List<Product> products);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        delete from ProductImage pi
        where pi.product = :product
    """)
    void deleteAllProductImageByProduct(@Param("product") Product product);
}
