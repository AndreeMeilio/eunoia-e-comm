package com.andreemeilioc.eunoia_e_comm.accounts.models.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "addresses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private String id;

    @Column(
            length = 25,
            nullable = false
    )
    private String country;
    @Column(
            length = 50,
            nullable = false
    )
    private String province;
    @Column(
            length = 50,
            nullable = false
    )
    private String city;
    @Column(
            length = 50,
            nullable = false
    )
    private String street;
    @Column(
            length = 8,
            nullable = false
    )
    private String postalCode;
    @Column(
            length = 25
    )
    private String alias;
    private Double latitude;
    private Double longitude;
    @ColumnDefault("false")
    private Boolean isDefault;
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

    public Address(
            String country,
            String province,
            String city,
            String street,
            String postalCode,
            String alias,
            Double latitude,
            Double longitude,
            Boolean isDefault
    ) {
        this.country = country;
        this.province = province;
        this.city = city;
        this.street = street;
        this.postalCode = postalCode;
        this.alias = alias;
        this.latitude = latitude;
        this.longitude = longitude;
        this.isDefault = isDefault;
    }

    @ManyToOne
    @JoinColumn(name = "account_profile_id")
    private AccountProfile accountProfile;
}
