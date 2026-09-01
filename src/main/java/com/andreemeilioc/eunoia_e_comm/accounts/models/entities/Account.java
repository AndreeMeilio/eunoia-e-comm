package com.andreemeilioc.eunoia_e_comm.accounts.models.entities;

import com.andreemeilioc.eunoia_e_comm.orders.models.entities.Order;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.ReviewProduct;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "accounts")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Account implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private String id;
    @Column(
            nullable = false,
            unique = true,
            length = 10
    )
    private String username;
    @Column(
            nullable = false
    )
    private String password;
    @ColumnDefault("false")
    private Boolean isDisabled;
    @ColumnDefault("false")
    private Boolean isBlacklisted;
    @ColumnDefault("false")
    private Boolean isVerified;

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

    public Account(String accountId, String username, Set<Role> accountRoles) {
        this.id = accountId;
        this.username = username;
        this.accountRoles = accountRoles;
    }

    public Account(String accountId, String username, String password, AccountProfile accountProfile) {
        this.id = accountId;
        this.username = username;
        this.password = password;
        this.isBlacklisted = false;
        this.isDisabled = false;
        this.accountProfile = accountProfile;
    }

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "account_profile_id",
            unique = true
    )
    private AccountProfile accountProfile;

    @ManyToMany
    @JoinTable(
            name = "account_roles",
            joinColumns = @JoinColumn(name = "account_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> accountRoles = new HashSet<>();

    @OneToMany(mappedBy = "seller", orphanRemoval = true)
    private Set<Product> products = new HashSet<>();

    @OneToMany(mappedBy = "account", orphanRemoval = true)
    private Set<ReviewProduct> reviewProducts = new HashSet<>();

    @OneToMany(mappedBy = "account")
    private Set<Order> orders = new HashSet<>();

    @OneToMany(mappedBy = "account", orphanRemoval = true)
    private Set<Address> addresses = new HashSet<>();

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return accountRoles;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !isBlacklisted;
    }

    @Override
    public boolean isEnabled() {
        return !isDisabled;
    }
}
