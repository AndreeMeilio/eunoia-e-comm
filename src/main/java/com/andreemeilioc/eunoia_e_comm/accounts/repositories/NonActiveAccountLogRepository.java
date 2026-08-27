package com.andreemeilioc.eunoia_e_comm.accounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.NonActiveAccountLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface NonActiveAccountLogRepository extends JpaRepository<NonActiveAccountLog, String>, JpaSpecificationExecutor<NonActiveAccountLog> {
}
