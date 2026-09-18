package com.andreemeilioc.eunoia_e_comm.accounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.TokenBlacklisted;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface TokenBlacklistedRepository extends JpaRepository<TokenBlacklisted, String> {
    boolean existsByToken(String token);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("""
        delete from TokenBlacklisted tb
        where tb.account.id = :accountId
        and tb.expirationDate < current_timestamp
    """)
    void deleteAllExpiredTokenBlackListedByAccount(@Param("accountId") String accountId);
}
