package com.andreemeilioc.eunoia_e_comm.accounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.AccountProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountProfileRepository extends JpaRepository<AccountProfile, String> {
    AccountProfile findByEmail(String email);
    boolean existsByEmail(String email);
}
