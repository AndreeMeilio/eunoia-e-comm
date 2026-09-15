package com.andreemeilioc.eunoia_e_comm.core.configs.auditing;

import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.AuditorAware;

import java.util.Optional;

public class AuditorAwareImpl implements AuditorAware<String> {
    @Autowired
    private AuthUtils authUtils;

    @Override
    public Optional<String> getCurrentAuditor() {
        try {
            return Optional.of(authUtils.getActiveAccountId());
        } catch (Exception ignored){
            return Optional.of("-");
        }
    }
}
