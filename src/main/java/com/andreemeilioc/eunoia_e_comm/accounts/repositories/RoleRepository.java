package com.andreemeilioc.eunoia_e_comm.accounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Role;
import com.andreemeilioc.eunoia_e_comm.accounts.models.enums.RoleNameEnum;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, String> {
    Optional<Role> findByRoleName(RoleNameEnum roleName);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select a from Account a
        join a.accountRoles r
        where r.roleName = :roleName
        and a.id = :accountId
    """)
    Optional<Account> findByRoleNameAndAccountId(@Param("roleName") RoleNameEnum roleName, @Param("accountId") String accountId);
}
