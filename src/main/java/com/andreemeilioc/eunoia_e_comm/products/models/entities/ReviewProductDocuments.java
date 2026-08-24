package com.andreemeilioc.eunoia_e_comm.products.models.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "review_product_documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ReviewProductDocuments {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private String id;
    @Column(
            nullable = false
    )
    private String document;

    @CreationTimestamp
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(
            name = "updated_at",
            nullable = false
    )
    private LocalDateTime updatedAt;

    public ReviewProductDocuments(String document, ReviewProduct reviewProduct) {
        this.document = document;
        this.reviewProduct = reviewProduct;
    }

    @ManyToOne
    @JoinColumn(name = "review_product_id")
    private ReviewProduct reviewProduct;
}
