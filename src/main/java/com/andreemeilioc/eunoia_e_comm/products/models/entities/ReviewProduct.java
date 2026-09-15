package com.andreemeilioc.eunoia_e_comm.products.models.entities;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Entity
@Table(name = "review_products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReviewProduct extends MetadataBaseEntity {

    private Integer rating;
    private String comment;

    public ReviewProduct(Integer rating, String comment) {
        this.rating = rating;
        this.comment = comment;
    }

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;

    @OneToMany(
            mappedBy = "reviewProduct",
            cascade = CascadeType.ALL,
            fetch = FetchType.EAGER,
            orphanRemoval = true
    )
    private Set<ReviewProductDocuments> reviewProductDocuments;
}
