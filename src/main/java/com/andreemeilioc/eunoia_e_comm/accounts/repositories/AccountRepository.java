package com.andreemeilioc.eunoia_e_comm.accounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface AccountRepository extends JpaRepository<Account, String> {
    Account findByUsername(String username);
    Optional<Account> findByAccountProfileEmail(String email);
    boolean existsByUsernameOrAccountProfileEmail(String username, String email);
    boolean existsByIdAndAccountRolesContains(String accountId, Role role);

    @Query("""
        select
            new com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account(
                ac.id, ac.username, ac.isDisabled, ac.isBlacklisted, ac.isVerified,
                new com.andreemeilioc.eunoia_e_comm.accounts.models.entities.AccountProfile(aca.email)
            )
        from Account ac
        left join ac.accountProfile aca
        where ac.id = :id
    """)
    Account getAccountAndProfileById(@Param("id") String accountId);
}
