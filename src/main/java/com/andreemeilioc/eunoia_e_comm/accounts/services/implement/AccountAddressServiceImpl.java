package com.andreemeilioc.eunoia_e_comm.accounts.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.mappers.AccountAddressMapper;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountAddressWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Address;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountAddressRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountAddressSpecification;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountAddressServiceContract;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountProfileServiceContract;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.BussinessRequirementInvalidException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AccountAddressServiceImpl implements AccountAddressServiceContract {

    @Autowired
    private AccountAddressRepository accountAddressRepository;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private AccountAddressMapper accountAddressMapper;

    @Autowired
    private AccountProfileServiceContract accountProfileServiceContract;
    @Autowired
    private AccountServiceContract accountServiceContract;

    @Autowired
    private AuthUtils authUtils;

    @Override
    public Page<AccountAddressBasicResponse> getAllAccountAddress(Integer page, Integer size, String sortBy, String sortOrder, String key) throws JwtTokenException {
        Account account = authUtils.getActiveAccount();

        Specification<Address> spec = AccountAddressSpecification.accountEquals(account);
        if (key != null && !key.isEmpty())
            spec = spec.and(AccountAddressSpecification.searchAddressByKey(key));

        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        return accountAddressRepository.findAll(spec, pageable).map(address -> accountAddressMapper.accountEntityToBasicResponseDto(address));
    }

    @Override
    public AccountAddressWritingResponse createAccountAddress(AccountAddressWritingRequest request) throws JwtTokenException {
        final Account account = authUtils.getActiveAccount();

        Address address = accountAddressMapper.accountAddressWritingRequestToEntity(request);

        address.setIsDefault(account.getAddresses().isEmpty());
        address.setAccount(account);

        return accountAddressMapper.accountEntityToWritingResponseDto(accountAddressRepository.save(address));
    }

    @Override
    public AccountAddressBasicResponse getDetailAccountAddress(String accountAddressId) {
        final Account account = authUtils.getActiveAccount();
        final Address address = accountAddressRepository.findById(accountAddressId).orElseThrow(
                () -> new ResourceNotFoundException("Account Address with id " + accountAddressId + " has not found")
        );

        if (!address.getAccount().equals(account)) throw new BussinessRequirementInvalidException("You don't have the permission to access this address");

        return accountAddressMapper.accountEntityToBasicResponseDto(
                address
        );
    }

    @Transactional
    @Override
    public AccountAddressWritingResponse updateAccountAddress(AccountAddressWritingRequest request, String accountAddressId) {
        final Account account = authUtils.getActiveAccount();

        Address address = accountAddressRepository.findById(accountAddressId).orElseThrow(
                () -> new ResourceNotFoundException("Account Address with id " + accountAddressId + " has not found")
        );

        if (!address.getAccount().equals(account)) throw new BussinessRequirementInvalidException("You don't have the permission to update this address");

        address.setCountry(request.getCountry());
        address.setProvince(request.getProvince());
        address.setCity(request.getCity());
        address.setStreet(request.getStreet());
        address.setPostalCode(request.getPostalCode());
        address.setAlias(request.getAlias());
        address.setLatitude(request.getLatitude());
        address.setLongitude(request.getLongitude());

        return accountAddressMapper.accountEntityToWritingResponseDto(address);
    }

    @Transactional
    @Override
    public Boolean deleteAccountAddress(String accountAddressId) {
        final Account account = authUtils.getActiveAccount();
        Address address = accountAddressRepository.findById(accountAddressId).orElseThrow(
                () -> new ResourceNotFoundException("Account Address with id " + accountAddressId + " has not found")
        );

        if (!address.getAccount().equals(account)) throw new BussinessRequirementInvalidException("You don't have the permission to access this address");

        accountAddressRepository.delete(address);

        Optional<Address> addressToBeTheNextDefault = accountAddressRepository.findFirstByAccountOrderByCreatedAtDesc(account);
        addressToBeTheNextDefault.ifPresent(value -> value.setIsDefault(true));

        return true;
    }

    @Transactional
    @Override
    public AccountAddressBasicResponse updateDefaultAccountAddress(String accountAddressId) throws JwtTokenException{
        final Account account = authUtils.getActiveAccount();

        Address address = accountAddressRepository.findById(accountAddressId).orElseThrow(
                () -> new ResourceNotFoundException("Account Address with id " + accountAddressId + " has not found")
        );
        if (!address.getAccount().equals(account)) throw new BussinessRequirementInvalidException("You don't have the permission to access this address");

        Optional<Address> currentDefaultAddress = accountAddressRepository.getDefaultAccountAddressByAccountId(authUtils.getActiveAccountId());

        address.setIsDefault(true);
        currentDefaultAddress.ifPresent(value -> value.setIsDefault(false));

        return accountAddressMapper.accountEntityToBasicResponseDto(address);
    }
}
