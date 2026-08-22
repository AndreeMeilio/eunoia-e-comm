package com.andreemeilioc.eunoia_e_comm.discounts.models.entities;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "discounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Discount {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private String id;

    @Column(
            nullable = false,
            length = 25,
            unique = true
    )
    private String discountName;
    @Column(
            nullable = false
    )
    private Integer discountValue;
    @Column(
            nullable = false
    )
    @Enumerated(EnumType.STRING)

    private DiscountValueTypeEnum discountValueType;
    private String description;
    @Column(
            nullable = false
    )
    private LocalDateTime startDate;
    @Column(
            nullable = false
    )
    private LocalDateTime endDate;
    @ColumnDefault("0.00")
    private BigDecimal minimumPurchase;
    @Enumerated(EnumType.STRING)

    private DiscountTypeEnum type;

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

    public Discount(
            String discountName,
            Integer discountValue,
            DiscountValueTypeEnum discountValueType,
            String description,
            LocalDateTime startDate,
            LocalDateTime endDate,
            BigDecimal minimumPurchase,
            DiscountTypeEnum type
    ) {
        this.discountName = discountName;
        this.discountValue = discountValue;
        this.discountValueType = discountValueType;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.minimumPurchase = minimumPurchase;
        this.type = type;
    }

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;

    @ManyToMany(mappedBy = "discounts")
    private Set<Product> products;
}
