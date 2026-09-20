package com.andreemeilioc.eunoia_e_comm.accounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.NonActiveAccountLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface NonActiveAccountLogRepository extends JpaRepository<NonActiveAccountLog, String>, JpaSpecificationExecutor<NonActiveAccountLog> {

    @Query("""
        select naal from NonActiveAccountLog naal
        left join fetch naal.account naala
        left join fetch naala.accountProfile naalaap
        left join fetch naal.actionBy naalab
        left join fetch naalab.accountProfile naalabap
        where naal.id in :ids
    """)
    Set<NonActiveAccountLog> getAllNonActiveAccountLogCompletedByIdsIn(@Param("ids") List<String> ids);
}
