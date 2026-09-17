package com.andreemeilioc.eunoia_e_comm.accounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, String> {
    Account findByUsername(String username);
    Optional<Account> findByAccountProfileEmail(String email);

    boolean existsByUsernameOrAccountProfileEmail(String username, String email);

    boolean existsByIdAndAccountRolesContains(String accountId, Role role);
}
