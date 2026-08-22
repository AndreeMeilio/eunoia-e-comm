package com.andreemeilioc.eunoia_e_comm.accounts.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.mappers.AccountMapper;
import com.andreemeilioc.eunoia_e_comm.accounts.mappers.RoleMapper;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.RoleWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountRoleWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.RoleBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Role;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.RoleNameEnum;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.RoleRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.RoleServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceUniqueException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RoleServiceImpl implements RoleServiceContract {
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private RoleMapper roleMapper;

    @Override
    public Page<RoleBasicResponse> getAllRoles(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    ) {
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        final Page<Role> roles = roleRepository.findAll(pageable);

        return roles.map(role -> roleMapper.roleEntityToResponseDto(role));
    }

    @Override
    public RoleBasicResponse getSpesificRole(String id) {
        return roleMapper.roleEntityToResponseDto(
                roleRepository.findById(id).orElseThrow(
                        () -> new ResourceNotFoundException("Role with id " + id + " has not found")
                )
        );
    }

    @Override
    public RoleBasicResponse createRole(RoleWritingRequest request) {
        return roleMapper.roleEntityToResponseDto(
                roleRepository.save(new Role(RoleNameEnum.valueOf(request.getRoleName())))
        );
    }

    @Transactional
    @Override
    public RoleBasicResponse updateRole(RoleWritingRequest request, String id) {
        Role role = roleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Role with id " + id + " has not found"));
        role.setRoleName(RoleNameEnum.valueOf(request.getRoleName()));

        return roleMapper.roleEntityToResponseDto(role);
    }

    @Override
    public Boolean deleteRole(String id) {
        Role role = roleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Role with id " + id + " has not found"));

        roleRepository.delete(role);
        return true;
    }
}
