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
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.*;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.core.utils.JwtUtils;
import com.andreemeilioc.eunoia_e_comm.mailers.services.contract.EmailServiceContract;
import io.jsonwebtoken.Claims;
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

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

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
    private AccountVerificationRepository accountVerificationRepository;
    @Autowired
    private EmailServiceContract emailServiceContract;
    @Autowired
    private AuthUtils authUtils;
    @Autowired
    private JwtUtils jwtUtils;

    @Transactional
    @Override
    public AccountEssentialAuthResponse registerAccount(AccountRegisterRequest request) {
        // VERIFICATION EMAIL AND USERNAME IF ALREADY EXISTS OR BEING DISABLED OR BLACKLISTS
        final Account checkExistsAccount = accountRepository.findByUsername(request.getUsername());
        final AccountProfile checkExistsAccountProfileByEmail = accountProfileRepository.findByEmail(request.getEmail());

        if (checkExistsAccount != null){
            if (!checkExistsAccount.isAccountNonLocked()) throw new BussinessRequirementInvalidException("username is being used and it has been on the blacklist");

            if (!checkExistsAccount.isEnabled()) throw new BussinessRequirementInvalidException("username is being used and currently disabled, please activate again");

            throw new BussinessRequirementInvalidException("username has already been used by other");
        }

        if (checkExistsAccountProfileByEmail != null) throw new BussinessRequirementInvalidException("email has already been used by other");

        // PROCESS NEW ACCOUNT
        AccountProfile accountProfile = accountProfileRepository.save(new AccountProfile(request.getEmail()));
        Account account = accountRepository.save(new Account(
                null,
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                accountProfile
        ));
        account = accountAddRole(account, RoleNameEnum.ROLE_CUSTOMER);
        account.setIsVerified(false);

        return accountMapper.accountEntityToEssentialAuthResponse(account);
    }

    @Override
    public Account loginAccount(AccountLoginRequest login) {
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = UsernamePasswordAuthenticationToken.unauthenticated(login.getUsername(), login.getPassword());
        Authentication authentication = authenticationManager.authenticate(usernamePasswordAuthenticationToken);

        Account accountAuth = (Account) authentication.getPrincipal();

        if (checkForActiveAccount(Objects.requireNonNull(accountAuth))
        && checkForVerifiedAccount(accountAuth))
            SecurityContextHolder.getContext().setAuthentication(authentication);

        return accountAuth;
    }

    @Override
    public Account checkAndGetAccount(String accountId) {
        return accountRepository.findById(accountId).orElseThrow(
                () -> new ResourceNotFoundException("Account with id " + accountId + " has not found")
        );
    }

    @Transactional
    @Override
    public Boolean sendVerificationAccountLink(String email, Account preAccount) {
        final Account account = preAccount != null ? preAccount : accountRepository.findByAccountProfileEmail(email).orElseThrow(
                () -> new ResourceNotFoundException("Account with email " + email + " has not found")
        );

        accountVerificationRepository.deleteAllAccountVerificationQuery(account, AccountVerificationType.EMAIL_VERIFICATION);

        final String codeVerification = authUtils.generateCodeVerification(account.getUsername(), email);
        final Map<String, String> dataClaims = Map.of(
                "codeVerification", URLEncoder.encode(codeVerification, StandardCharsets.UTF_8)
        );
        final String token = jwtUtils.generateTokenForData(email, dataClaims);

        final AccountVerification accountVerificationData = new AccountVerification(
                codeVerification,
                LocalDateTime.now(),
                null,
                account,
                AccountVerificationType.EMAIL_VERIFICATION
        );

        accountVerificationRepository.save(accountVerificationData);
        emailServiceContract.sendVerificationAccountToEmail(email, token);

        return true;
    }

    @Transactional
    @Override
    public Boolean verifyAccountVerification(String code) {
        if (code == null || code.isEmpty())
            throw new BussinessRequirementInvalidException("Proses verification account has failed");

        final Claims claims = jwtUtils.validateAndGetData(code);
        final String codeVerification = URLDecoder.decode(claims.get("codeVerification").toString(), StandardCharsets.UTF_8);
        final String emailAccount = claims.getSubject();

        Account account = accountRepository.findByAccountProfileEmail(emailAccount).orElseThrow(
                () -> new ResourceNotFoundException("Account for verification has not found")
        );

        AccountVerification accountVerification = accountVerificationRepository.findByAccountAndType(account, AccountVerificationType.EMAIL_VERIFICATION).orElseThrow(
                () -> new AuthenticationMistakeException("The verification data has not found")
        );

        if (!codeVerification.equals(accountVerification.getCode()))
            throw new AuthenticationMistakeException("The verification code has not match with our database");

        accountVerification.setVerifiedAt(LocalDateTime.now());
        account.setIsVerified(true);
        account.setIsDisabled(false);

        return true;
    }

    @Override
    public AccountRoleWritingResponse accountAddRole(RoleWritingRequest request) throws JwtTokenException {
        final Account actionBy = authUtils.getActiveAccount();
        if (actionBy.getAccountRoles().stream().noneMatch(role -> role.getRoleName().equals(RoleNameEnum.ROLE_ADMIN))) throw new BussinessRequirementInvalidException("You are forbidden to add another account roles");

        Account account = accountRepository.findById(request.getAccountId()).orElseThrow(
                () -> new ResourceNotFoundException("Account with id " + request.getAccountId() + " has not found")
        );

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
        final Account actionBy = authUtils.getActiveAccount();
        if (actionBy.getAccountRoles().stream().noneMatch(role -> role.getRoleName().equals(RoleNameEnum.ROLE_ADMIN))) throw new BussinessRequirementInvalidException("You are forbidden to add another account roles");

        Account account = accountRepository.findById(request.getAccountId()).orElseThrow(
                () -> new ResourceNotFoundException("Account with id " + request.getAccountId() + " has not found")
        );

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
        account.setIsVerified(false);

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

    @Transactional
    @Override
    public Boolean sendEmailForgotPassword(String email) {
        final Account account = accountRepository.findByAccountProfileEmail(email).orElseThrow(
                () -> new ResourceNotFoundException("Account by email " + email + " has not found")
        );

        accountVerificationRepository.deleteAllAccountVerificationQuery(account, AccountVerificationType.FORGOT_PASSWORD);

        final String codeVerification = authUtils.generateCodeVerification(account.getUsername(), account.getAccountProfile().getEmail());
        final Map<String, String> dataClaims = Map.of(
                "codeVerification", URLEncoder.encode(codeVerification, StandardCharsets.UTF_8)
        );
        final String token = jwtUtils.generateTokenForData(email, dataClaims);

        final AccountVerification accountVerificationData = new AccountVerification(
                codeVerification,
                LocalDateTime.now(),
                null,
                account,
                AccountVerificationType.FORGOT_PASSWORD
        );

        accountVerificationRepository.save(accountVerificationData);
        emailServiceContract.sendVerificationFormForgotPassword(account.getAccountProfile().getEmail(), token);

        return true;
    }

    @Transactional
    @Override
    public Boolean updatePasswordFromForgotPassword(AccountForgotPasswordRequest request) {
        final Claims claims = jwtUtils.validateAndGetData(request.getCode());
        final String codeVerification = URLDecoder.decode(claims.get("codeVerification").toString(), StandardCharsets.UTF_8);
        final String emailAccount = claims.getSubject();

        Account account = accountRepository.findByAccountProfileEmail(emailAccount).orElseThrow(
                () -> new ResourceNotFoundException("Account for verification has not found")
        );

        AccountVerification accountVerification = accountVerificationRepository.findByAccountAndType(account, AccountVerificationType.FORGOT_PASSWORD).orElseThrow(
                () -> new AuthenticationMistakeException("The verification data has not found")
        );

        if (!codeVerification.equals(accountVerification.getCode()))
            throw new AuthenticationMistakeException("The verification code has not match with our database");

        accountVerification.setVerifiedAt(LocalDateTime.now());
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
            throw new AuthenticationMistakeException("Your account has been disabled, please verify your account email again");

        if (account.getIsBlacklisted())
            throw new AuthenticationMistakeException("Your account has been on the Blacklisted");

        return true;
    }

    private Boolean checkForVerifiedAccount(Account account){
        if (account.getIsVerified() == null || !account.getIsVerified())
            throw new AuthenticationMistakeException("Your account has not been verified yet");

        return true;
    }
}
