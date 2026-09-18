package com.andreemeilioc.eunoia_e_comm.products.repositories;

import com.andreemeilioc.eunoia_e_comm.products.models.entities.ReviewProductDocuments;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewProductDocumentRepository extends JpaRepository<ReviewProductDocuments, String> {
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("delete from ReviewProductDocuments rp where rp.id in :reviewProductDocumentIds")
    void deleteReviewProductDocumentByQuery(@Param("reviewProductDocumentIds") List<String> reviewProductDocumentId);

    boolean existsByIdAndReviewProductAccountId(String id, String accountId);
}
