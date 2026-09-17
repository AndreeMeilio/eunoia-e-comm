package com.andreemeilioc.eunoia_e_comm.accounts.models.entities;

import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseWithVersionEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "addresses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Address extends MetadataBaseWithVersionEntity {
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;
}
