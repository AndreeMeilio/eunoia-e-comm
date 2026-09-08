package com.andreemeilioc.eunoia_e_comm.products.models.entities;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.discounts.models.entities.Discount;
import com.andreemeilioc.eunoia_e_comm.products.models.enums.ProductStatusEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private String id;

    @Column(
            nullable = false,
            length = 25
    )
    private String productName;
    private String description;
    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    @ColumnDefault("0.00")
    private BigDecimal unitPrice;
    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    @ColumnDefault("0.00")
    private BigDecimal stock;
    @Enumerated(value = EnumType.STRING)

    @Column(
            columnDefinition = "varchar default 'ACTIVE'"
    )
    private ProductStatusEnum status;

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

    public Product(
            String productName,
            String description,
            BigDecimal unitPrice,
            BigDecimal stock,
            ProductStatusEnum status,
            String image
    ) {
        this.productName = productName;
        this.description = description;
        this.unitPrice = unitPrice;
        this.stock = stock;
        this.status = status;
    }

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne
    @JoinColumn(name = "seller_id")
    private Account seller;

    @OneToMany(mappedBy = "product")
    private Set<ReviewProduct> reviewProducts = new HashSet<>();

    @OneToMany(mappedBy = "product", orphanRemoval = true)
    private Set<ProductImage> images = new HashSet<>();

    @ManyToMany(mappedBy = "allowedProducts")
    private Set<Discount> availableDiscount;
}
