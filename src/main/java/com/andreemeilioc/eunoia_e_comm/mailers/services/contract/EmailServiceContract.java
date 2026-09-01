package com.andreemeilioc.eunoia_e_comm.mailers.services.contract;

public interface EmailServiceContract {
    void sendVerificationAccountToEmail(String email, String code);
}
