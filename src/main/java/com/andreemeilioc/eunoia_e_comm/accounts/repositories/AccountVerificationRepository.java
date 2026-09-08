package com.andreemeilioc.eunoia_e_comm.accounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.AccountVerification;
import com.andreemeilioc.eunoia_e_comm.accounts.models.enums.AccountVerificationType;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountVerificationRepository extends JpaRepository<AccountVerification, String> {

    @Transactional
    @Modifying
    void deleteAllByAccountAndType(Account account, AccountVerificationType type);
    Optional<AccountVerification> findByAccountAndType(Account account, AccountVerificationType type);

}
