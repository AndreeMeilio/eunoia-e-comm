package com.andreemeilioc.eunoia_e_comm.core.configs.auditing;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
@EnableJpaAuditing
public class AppAuditingConfiguration {
    @Bean
    public AuditorAware<String> auditorAware(){
        return new AuditorAwareImpl();
    }

    @Bean
    public Clock clockConfig(){
        return Clock.system(ZoneId.systemDefault());
    }
}
