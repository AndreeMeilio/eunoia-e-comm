package com.andreemeilioc.eunoia_e_comm.accounts.repositories;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Address;
import org.springframework.data.jpa.domain.Specification;

public class AccountAddressSpecification {
    public static Specification<Address> accountIdEquals(String accountId){
        return (root, query, criteriaBuilder) -> {
           if (accountId == null) return null;

           return criteriaBuilder.equal(
                   root.get("account").get("id"),
                   accountId
           );
        };
    }

    public static Specification<Address> searchAddressByKey(String key){
        if (key == null || key.isEmpty()) return null;

        Specification<Address> searchByCountry = (root, query, criteriaBuilder) ->
                criteriaBuilder.like(criteriaBuilder.lower(root.get("country")), "%" + key.toLowerCase() + "%");

        Specification<Address> searchByProvince = (root, query, criteriaBuilder) ->
                criteriaBuilder.like(criteriaBuilder.lower(root.get("province")), "%" + key.toLowerCase() + "%");

        Specification<Address> searchByCity = (root, query, criteriaBuilder) ->
                criteriaBuilder.like(criteriaBuilder.lower(root.get("city")), "%" + key.toLowerCase() + "%");

        Specification<Address> searchByStreet = (root, query, criteriaBuilder) ->
                criteriaBuilder.like(criteriaBuilder.lower(root.get("street")), "%" + key.toLowerCase() + "%");

        Specification<Address> searchByPostalCode = (root, query, criteriaBuilder) ->
                criteriaBuilder.like(criteriaBuilder.lower(root.get("postalCode")), "%" + key.toLowerCase() + "%");

        Specification<Address> searchByAlias = (root, query, criteriaBuilder) ->
                criteriaBuilder.like(criteriaBuilder.lower(root.get("alias")), "%" + key.toLowerCase() + "%");

        return Specification.anyOf(searchByCountry, searchByCity, searchByProvince, searchByStreet, searchByPostalCode);
    }
}
