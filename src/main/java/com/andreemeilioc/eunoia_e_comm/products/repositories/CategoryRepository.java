package com.andreemeilioc.eunoia_e_comm.products.repositories;

import com.andreemeilioc.eunoia_e_comm.products.models.entities.Category;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, String> , JpaSpecificationExecutor<Category> {

    boolean existsByCategoryNameIgnoreCase(String categoryName);

    @Modifying
    @Query("update Product pd set pd.category = null where pd.category = :category")
    void updateProductCategoryToNull(@Param("category") Category category);

    @Modifying
    @Query("update Product pd set pd.category = :category where pd.id in :products")
    void updateProductToSpecificCategory(@Param("category") Category category, @Param("products") List<String> products);

    @Modifying
    @Query("update Product pd set pd.category = null where pd.id in :products")
    void updateProductRemoveFromSpecificCategory(Category category, List<String> products);
}
