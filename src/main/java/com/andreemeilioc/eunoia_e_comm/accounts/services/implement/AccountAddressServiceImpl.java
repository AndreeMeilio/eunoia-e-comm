package com.andreemeilioc.eunoia_e_comm.accounts.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.mappers.AccountAddressMapper;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.requests.AccountAddressWritingRequest;
import com.andreemeilioc.eunoia_e_comm.accounts.models.dtos.responses.AccountAddressBasicResponse;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Address;
import com.andreemeilioc.eunoia_e_comm.accounts.repositories.AccountAddressRepository;
import com.andreemeilioc.eunoia_e_comm.accounts.services.contracts.AccountAddressServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.Optional;

@RequiredArgsConstructor
@Service
public class AccountAddressServiceImpl implements AccountAddressServiceContract {

    private final AccountAddressRepository accountAddressRepository;
    private final AccountAddressMapper accountAddressMapper;
    private final AuthUtils authUtils;

    @Override
    public Page<AccountAddressBasicResponse> getAllAccountAddress(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder,
            String key
    ) throws JwtTokenException {
        final Account account = authUtils.getActiveAccount();
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        return accountAddressRepository.findAllByAccount(pageable, account).map(accountAddressMapper::accountAddressEntityToBasicResponseDto);
    }

    @Override
    public AccountAddressBasicResponse createAccountAddress(AccountAddressWritingRequest request) throws JwtTokenException {
        final Account account = authUtils.getActiveAccount();

        Address address = accountAddressMapper.accountAddressWritingRequestToEntity(request);

        address.setIsDefault(!accountAddressRepository.existsByAccount(account));
        address.setAccount(account);

        return accountAddressMapper.accountAddressEntityToBasicResponseDto(accountAddressRepository.save(address));
    }

    @PreAuthorize("@accountAddressServiceSecurity.checkForOwnership(#accountAddressId)")
    @Override
    public AccountAddressBasicResponse getDetailAccountAddress(String accountAddressId) {
        final Address address = accountAddressRepository.findById(accountAddressId).orElseThrow(
                () -> new ResourceNotFoundException("Account Address with id " + accountAddressId + " has not found")
        );

        return accountAddressMapper.accountAddressEntityToBasicResponseDto(
                address
        );
    }

    @PreAuthorize("@accountAddressServiceSecurity.checkForOwnership(#accountAddressId)")
    @Transactional
    @Override
    public AccountAddressBasicResponse updateAccountAddress(AccountAddressWritingRequest request, String accountAddressId) {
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

        return accountAddressMapper.accountAddressEntityToBasicResponseDto(address);
    }

    @PreAuthorize("@accountAddressServiceSecurity.checkForOwnership(#accountAddressId)")
    @Transactional
    @Override
    public Boolean deleteAccountAddress(String accountAddressId) {
        final Account account = authUtils.getActiveAccount();
        Address address = accountAddressRepository.findById(accountAddressId).orElseThrow(
                () -> new ResourceNotFoundException("Account Address with id " + accountAddressId + " has not found")
        );

        if (address.getIsDefault()){
            Optional<Address> addressToBeTheNextDefault = accountAddressRepository.findFirstByAccountOrderByCreatedAtDesc(account);
            addressToBeTheNextDefault.ifPresent(value -> value.setIsDefault(true));
        }

        accountAddressRepository.delete(address);
        return true;
    }

    @PreAuthorize("@accountAddressServiceSecurity.checkForOwnership(#accountAddressId)")
    @Transactional
    @Override
    public AccountAddressBasicResponse updateDefaultAccountAddress(String accountAddressId) throws JwtTokenException{
        final Account account = authUtils.getActiveAccount();

        accountAddressRepository.unsetAddressAccountDefault(account);

        Address address = accountAddressRepository.findById(accountAddressId).orElseThrow(
                () -> new ResourceNotFoundException("Account Address with id " + accountAddressId + " has not found")
        );
        address.setIsDefault(true);

        return accountAddressMapper.accountAddressEntityToBasicResponseDto(address);
    }
}
