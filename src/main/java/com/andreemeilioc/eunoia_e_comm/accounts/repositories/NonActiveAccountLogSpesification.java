package com.andreemeilioc.eunoia_e_comm.accounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.NonActiveAccountLog;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.NonActiveActionTypeEnum;
import org.springframework.data.jpa.domain.Specification;

public class NonActiveAccountLogSpesification {
    public static Specification<NonActiveAccountLog> accountIdEquals(String accountId){
        return (root, query, builder) -> {
            if (accountId == null || accountId.isEmpty()) return null;

            return builder.equal(
                    root.get("account").get("id"),
                    accountId
            );
        };
    }

    public static Specification<NonActiveAccountLog> actionByIdEquals(String actionById){
        return (root, query, builder) -> {
            if (actionById == null || actionById.isEmpty()) return null;

            return builder.equal(
                    root.get("actionBy").get("id"),
                    actionById
            );
        };
    }

    public static Specification<NonActiveAccountLog> actionEquals(String actionType){
        return (root, query, builder) -> {
            if (actionType == null) return null;

            try {
                return builder.equal(
                        root.get("action"),
                        NonActiveActionTypeEnum.valueOf(actionType)
                );
            } catch (Exception e){
                return null;
            }
        };
    }
}
