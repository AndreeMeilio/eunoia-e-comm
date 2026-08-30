package com.andreemeilioc.eunoia_e_comm.accounts.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.mappers.AccountMapper;
import com.andreemeilioc.eunoia_e_comm.accounts.mappers.NonActiveAccountMapper;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.*;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountEssentialAuthResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountRoleWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.NonActiveAccountBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.*;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.*;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.RoleServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.AuthenticationMistakeException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceUniqueException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;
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
    private NonActiveAccountMapper nonActiveAccountMapper;
    @Autowired
    private NonActiveAccountLogRepository nonActiveAccountLogRepository;
    @Autowired
    private AuthUtils authUtils;

    @Transactional
    @Override
    public AccountEssentialAuthResponse registerAccount(AccountRegisterRequest request) {
        AccountProfile accountProfile = accountProfileRepository.save(new AccountProfile(request.getEmail()));

        Account account = accountRepository.save(new Account(
                null,
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                accountProfile
        ));

        account = accountAddRole(account, RoleNameEnum.ROLE_CUSTOMER);

        return accountMapper.accountEntityToEssentialAuthResponse(account);
    }

    @Override
    public Account loginAccount(AccountLoginRequest login) {
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = UsernamePasswordAuthenticationToken.unauthenticated(login.getUsername(), login.getPassword());

        Authentication authentication = authenticationManager.authenticate(usernamePasswordAuthenticationToken);

        Account accountAuth = (Account) authentication.getPrincipal();

        if (checkForActiveAccount(Objects.requireNonNull(accountAuth)))
            SecurityContextHolder.getContext().setAuthentication(authentication);

        return accountAuth;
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

    @Transactional
    @Override
    public NonActiveAccountBasicResponse blacklistAccount(NonActiveBlacklistAccountWritingRequest request) {
        final Account actionBy = authUtils.getActiveAccount();

        Account accountToBlacklisted = accountRepository.findById(request.getAccountId()).orElseThrow(
                () -> new ResourceNotFoundException("Account with id " + request.getAccountId() + " has not found")
        );
        accountToBlacklisted.setIsBlacklisted(true);

        return nonActiveAccountMapper.nonActiveAccountEntityToBasicResponse(
                processNonActiveAccountLog(accountToBlacklisted, actionBy, NonActiveActionTypeEnum.BLACKLISTED, request.getReason())
        );
    }

    @Transactional
    @Override
    public NonActiveAccountBasicResponse openBlacklistAccount(NonActiveBlacklistAccountWritingRequest request) {
        final Account actionBy = authUtils.getActiveAccount();

        Account accountToBlacklisted = accountRepository.findById(request.getAccountId()).orElseThrow(
                () -> new ResourceNotFoundException("Account with id " + request.getAccountId() + " has not found")
        );
        accountToBlacklisted.setIsBlacklisted(false);

        return nonActiveAccountMapper.nonActiveAccountEntityToBasicResponse(
                processNonActiveAccountLog(accountToBlacklisted, actionBy, NonActiveActionTypeEnum.UNBLACKLISTED, request.getReason())
        );
    }

    @Transactional
    @Override
    public NonActiveAccountBasicResponse deactivateAccount(NonActiveAccountWritingRequest request) {
        Account account = authUtils.getActiveAccount();
        account.setIsDisabled(true);

        return nonActiveAccountMapper.nonActiveAccountEntityToBasicResponse(
                processNonActiveAccountLog(account, account, NonActiveActionTypeEnum.DISABLED, request.getReason())
        );
    }

    @Transactional
    @Override
    public NonActiveAccountBasicResponse activateAccount(NonActiveAccountWritingRequest request) {
        Account account = authUtils.getActiveAccount();
        account.setIsDisabled(false);

        return nonActiveAccountMapper.nonActiveAccountEntityToBasicResponse(
                processNonActiveAccountLog(account, account, NonActiveActionTypeEnum.UNDISABLED, request.getReason())
        );
    }

    @Override
    public Page<NonActiveAccountBasicResponse> getAllNonActiveAccountLog(Integer page, Integer size, String sortBy, String sortOrder, String accountId, String actionById, String actionType) {
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        Specification<NonActiveAccountLog> specification = Specification
                .where(
                        NonActiveAccountLogSpesification.accountIdEquals(accountId)
                )
                .and(NonActiveAccountLogSpesification.actionByIdEquals(actionById))
                .and(NonActiveAccountLogSpesification.actionEquals(actionType));

        Page<NonActiveAccountLog> nonActiveAccountLogPage = nonActiveAccountLogRepository.findAll(specification, pageable);

        return nonActiveAccountLogPage.map(log -> nonActiveAccountMapper.nonActiveAccountEntityToBasicResponse(log));
    }

    @Transactional
    @Override
    public Boolean changePassword(AccountChangePasswordRequest request) {
        Account account = authUtils.getActiveAccount();

        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = UsernamePasswordAuthenticationToken.unauthenticated(account.getUsername(), request.getOldPassword());

        authenticationManager.authenticate(usernamePasswordAuthenticationToken);

        account.setPassword(passwordEncoder.encode(request.getNewPassword()));
        return true;
    }

    private NonActiveAccountLog processNonActiveAccountLog(Account accountToBeNonActive, Account actionBy, NonActiveActionTypeEnum action, String reason){
        NonActiveAccountLog nonActiveAccountLog = new NonActiveAccountLog(
                action,
                LocalDateTime.now(),
                reason,
                accountToBeNonActive,
                actionBy
        );

        return nonActiveAccountLogRepository.save(nonActiveAccountLog);
    }

    private Boolean checkForActiveAccount(Account account) {
        if (account.getIsDisabled())
            throw new AuthenticationMistakeException("Your account has been disabled");

        if (account.getIsBlacklisted())
            throw new AuthenticationMistakeException("Your account has been on the Blacklisted");

        return true;
    }
}
