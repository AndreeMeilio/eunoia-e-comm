package com.andreemeilioc.eunoia_e_comm.products.models.entities;

import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "product_images")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductImage extends MetadataBaseEntity {
    @Column(
            nullable = false
    )
    private String productImage;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;
}
