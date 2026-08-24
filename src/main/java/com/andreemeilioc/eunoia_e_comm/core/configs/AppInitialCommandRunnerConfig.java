package com.andreemeilioc.eunoia_e_comm.core.configs;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Role;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.RoleNameEnum;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class AppInitialCommandRunnerConfig implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public void run(String... args) throws Exception {
        List<Role> roles = new ArrayList<>();
        roles.add(new Role(RoleNameEnum.ROLE_CUSTOMER));
        roles.add(new Role(RoleNameEnum.ROLE_ADMIN));
        roles.add(new Role(RoleNameEnum.ROLE_SELLER));

        if (roleRepository.findAll().isEmpty()){
            roleRepository.saveAll(roles);
        }
    }
}
