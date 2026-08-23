package com.andreemeilioc.eunoia_e_comm.accounts.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.mappers.AccountAddressMapper;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountAddressWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressWritingResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.AccountProfile;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Address;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountAddressRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountAddressServiceContract;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountProfileServiceContract;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    public Page<AccountAddressBasicResponse> getAllAccountAddress(Integer page, Integer size, String sortBy, String sortOrder) throws JwtTokenException {
        String accountId = authUtils.getActiveAccountId();
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        return accountAddressRepository.getAllAccountAddress(pageable, accountId).map(address -> accountAddressMapper.accountEntityToBasicResponseDto(address));
    }

    @Override
    public AccountAddressWritingResponse createAccountAddress(AccountAddressWritingRequest request) throws JwtTokenException {
        final Account account = authUtils.getActiveAccount();

        Address address = accountAddressMapper.accountAddressWritingRequestToEntity(request);
        address.setIsDefault(false);
        address.setAccount(account);

        return accountAddressMapper.accountEntityToWritingResponseDto(accountAddressRepository.save(address));
    }

    @Override
    public AccountAddressBasicResponse getDetailAccountAddress(String accountAddressId) {
        return accountAddressMapper.accountEntityToBasicResponseDto(
                accountAddressRepository.findById(accountAddressId).orElseThrow(
                        () -> new ResourceNotFoundException("Account Address with id " + accountAddressId + " has not found")
                )
        );
    }

    @Transactional
    @Override
    public AccountAddressWritingResponse updateAccountAddress(AccountAddressWritingRequest request, String accountAddressId) {
        Address address = accountAddressRepository.findById(accountAddressId).orElseThrow(
                () -> new ResourceNotFoundException("Account Address with id " + accountAddressId + " has not found")
        );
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

    @Override
    public Boolean deleteAccountAddress(String accountAddressId) {
        Address address = accountAddressRepository.findById(accountAddressId).orElseThrow(
                () -> new ResourceNotFoundException("Account Address with id " + accountAddressId + " has not found")
        );

        accountAddressRepository.delete(address);

        return true;
    }

    @Transactional
    @Override
    public AccountAddressBasicResponse updateDefaultAccountAddress(String accountAddressId) throws JwtTokenException{
        Optional<Address> currentDefaultAddress = accountAddressRepository.getDefaultAccountAddressByAccountId(authUtils.getActiveAccountId());
        Address address = accountAddressRepository.findById(accountAddressId).orElseThrow(
                () -> new ResourceNotFoundException("Account Address with id " + accountAddressId + " has not found")
        );
        address.setIsDefault(true);
        currentDefaultAddress.ifPresent(value -> value.setIsDefault(false));

        return accountAddressMapper.accountEntityToBasicResponseDto(address);
    }
}
