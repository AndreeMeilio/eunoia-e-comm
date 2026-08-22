package com.andreemeilioc.eunoia_e_comm.accounts.models.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "account_profile")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AccountProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private String id;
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

    @OneToOne(mappedBy = "accountProfile")
    private Account account;

    @OneToMany(mappedBy = "accountProfile", orphanRemoval = true)
    private Set<Address> addresses;
}
