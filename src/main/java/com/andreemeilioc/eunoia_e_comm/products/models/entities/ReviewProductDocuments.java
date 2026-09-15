package com.andreemeilioc.eunoia_e_comm.products.models.entities;

import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "review_product_documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReviewProductDocuments extends MetadataBaseEntity {
    @Column(
            nullable = false
    )
    private String document;

    @ManyToOne
    @JoinColumn(name = "review_product_id")
    private ReviewProduct reviewProduct;
}
