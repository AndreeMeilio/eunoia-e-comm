package com.andreemeilioc.eunoia_e_comm.accounts.models.enums;

public enum RoleNameEnum {
    ROLE_ADMIN,
    ROLE_CUSTOMER,
    ROLE_SELLER;

    public String simpleName(){
        return this.name().substring(5);
    }
}
