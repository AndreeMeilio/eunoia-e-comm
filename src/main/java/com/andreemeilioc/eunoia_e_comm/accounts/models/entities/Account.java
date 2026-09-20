package com.andreemeilioc.eunoia_e_comm.accounts.models.entities;

import com.andreemeilioc.eunoia_e_comm.core.entities.MetadataBaseWithVersionEntity;
import com.andreemeilioc.eunoia_e_comm.orders.models.entities.Order;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.ReviewProduct;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "accounts")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class Account extends MetadataBaseWithVersionEntity implements UserDetails {
    @Column(
            nullable = false,
            unique = true,
            length = 25
    )
    private String username;
    @Column(
            nullable = false
    )
    private String password;
    private Boolean isDisabled = false;
    private Boolean isBlacklisted = false;
    private Boolean isVerified = false;

    public Account(String accountId, String username, Set<Role> accountRoles) {
        super.setId(accountId);
        this.username = username;
        this.accountRoles = accountRoles;
    }

    public Account(String accountId, String username, String password, AccountProfile accountProfile) {
        super.setId(accountId);
        this.username = username;
        this.password = password;
        this.isBlacklisted = false;
        this.isDisabled = false;
        this.accountProfile = accountProfile;
    }

    public Account(String accountId, String username, Boolean isDisabled, Boolean isBlacklisted, Boolean isVerified, AccountProfile accountProfile) {
        super.setId(accountId);
        this.username = username;
        this.isDisabled = isDisabled;
        this.isBlacklisted = isBlacklisted;
        this.isVerified = isVerified;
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
