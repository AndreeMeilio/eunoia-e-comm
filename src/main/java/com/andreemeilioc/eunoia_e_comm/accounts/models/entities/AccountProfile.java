package com.andreemeilioc.eunoia_e_comm.accounts.models.entities;

import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseWithVersionEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "account_profile")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountProfile extends MetadataBaseWithVersionEntity {
    @Column(
            nullable = false,
            unique = true
    )
    private String email;
    @Column(
            length = 25
    )
    private String firstName;
    @Column(
            length = 25
    )
    private String lastName;
    @Column(
            length = 25
    )
    private String alias;
    @Column(
            length = 13
    )
    private String phoneNumber;

    public AccountProfile(
            String email,
            String firstName,
            String lastName,
            String alias,
            String phoneNumber
    ) {
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.alias = alias;
        this.phoneNumber = phoneNumber;
    }

    public AccountProfile(String email) {
        this.email = email;
    }

    @OneToOne(mappedBy = "accountProfile")
    private Account account;
}
