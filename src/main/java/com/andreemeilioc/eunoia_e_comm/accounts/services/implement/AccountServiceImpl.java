package com.andreemeilioc.eunoia_e_comm.accounts.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.mappers.AccountMapper;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountLoginRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountRegisterRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.RoleWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountEssentialAuthResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountRoleWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.AccountProfile;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Role;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.RoleNameEnum;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountProfileRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.RoleRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.RoleServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceUniqueException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AccountServiceImpl implements AccountServiceContract {

    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private AccountMapper accountMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AccountProfileRepository accountProfileRepository;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private RoleServiceContract roleServiceContract;
    @Autowired
    private AuthUtils authUtils;

    @Transactional
    @Override
    public AccountEssentialAuthResponse registerAccount(AccountRegisterRequest request) {
        AccountProfile accountProfile = accountProfileRepository.save(new AccountProfile(request.getEmail()));

        Account account = accountRepository.save(new Account(
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                accountProfile
        ));

        try {
            account = accountAddRole(account, RoleNameEnum.ROLE_CUSTOMER);
        } catch (Exception ignored){}

        return accountMapper.accountEntityToEssentialAuthResponse(account);
    }

    @Override
    public Account loginAccount(AccountLoginRequest login) {
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = UsernamePasswordAuthenticationToken.unauthenticated(login.getUsername(), login.getPassword());

        Authentication authentication = authenticationManager.authenticate(usernamePasswordAuthenticationToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        return (Account) authentication.getPrincipal();
    }

    @Override
    public Account checkAndGetAccount(String accountId) {
        return accountRepository.findById(accountId).orElseThrow(
                () -> new ResourceNotFoundException("Account with id " + accountId + " has not found")
        );
    }

    @Override
    public AccountRoleWritingResponse accountAddRole(RoleWritingRequest request) throws JwtTokenException {
        Account account = authUtils.getActiveAccount();

        return accountMapper.accountEntityToAccountRoleWritingResponse(accountAddRole(account, RoleNameEnum.valueOf(request.getRoleName())));
    }

    @Override
    public Account accountAddRole(Account account, RoleNameEnum role) {
        Role roleData = roleRepository.findByRoleName(role).orElseThrow(() -> new ResourceNotFoundException("Role with roleName " + role.name() + " has not found"));

        Optional<Account> checkForRoleInAccount = roleRepository.findByRoleNameAndAccountId(role, account.getId());
        if (checkForRoleInAccount.isPresent()) throw new ResourceUniqueException("Role for this account has already been exist");

        account.getAccountRoles().add(roleData);
        account = accountRepository.save(account);
        return account;
    }

    @Override
    public AccountRoleWritingResponse accountRemoveRole(RoleWritingRequest request) throws JwtTokenException {
        Account account = authUtils.getActiveAccount();

        return accountMapper.accountEntityToAccountRoleWritingResponse(accountRemoveRole(account, RoleNameEnum.valueOf(request.getRoleName())));
    }

    @Override
    public Account accountRemoveRole(Account account, RoleNameEnum role) {
        Role roleData = roleRepository.findByRoleName(role).orElseThrow(() -> new ResourceNotFoundException("Role with roleName " + role.name() + " has not found"));

        Optional<Account> checkForRoleInAccount = roleRepository.findByRoleNameAndAccountId(role, account.getId());
        if (checkForRoleInAccount.isEmpty()) throw new ResourceUniqueException("Role for this account has not been exist");

        account.getAccountRoles().remove(roleData);
        account = accountRepository.save(account);

        return account;
    }
}
