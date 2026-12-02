package com.Bank.tujbank.service;


import com.Bank.tujbank.dto.AccountHolderResponseDTO;
import com.Bank.tujbank.dto.AccountRequestDTO;
import com.Bank.tujbank.dto.AccountResponseDTO;
import com.Bank.tujbank.enums.HolderType;
import com.Bank.tujbank.enums.MandateType;
import com.Bank.tujbank.exception.AccountNotFoundException;
import com.Bank.tujbank.exception.CustomerNotFoundException;
import com.Bank.tujbank.model.Account;
import com.Bank.tujbank.model.AccountHolder;
import com.Bank.tujbank.model.Customer;
import com.Bank.tujbank.repository.AccountHolderRepository;
import com.Bank.tujbank.repository.AccountRepository;
import com.Bank.tujbank.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccountService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final AccountNumberGenerator accountNumberGenerator;
    private final AccountHolderRepository accountHolderRepository;


    public AccountService(CustomerRepository customerRepository,
                          AccountRepository accountRepository,
                          AccountNumberGenerator accountNumberGenerator,
                          AccountHolderRepository accountHolderRepository) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.accountNumberGenerator = accountNumberGenerator;
        this.accountHolderRepository = accountHolderRepository;
    }

    @Transactional
    public AccountResponseDTO createAccount(AccountRequestDTO dto) {
        Customer customer = customerRepository.findById(dto.customerId())
                .orElseThrow(() -> new CustomerNotFoundException(dto.customerId()));

        Account account = new Account();
        account.setAccountNumber(accountNumberGenerator.generate());
        account.setType(dto.type());

        AccountHolder holder = new AccountHolder();
        holder.setAccount(account);
        holder.setCustomer(customer);
        holder.setHolderType(HolderType.PRIMARY);
        holder.setMandateType(MandateType.OR);

        account.getHolders().add(holder);
        Account saved = accountRepository.save(account);
        return toDto(saved, holder);   // ✅
    }

    private AccountResponseDTO toDto(Account account, AccountHolder primaryHolder) {
        return new AccountResponseDTO(
                account.getId(),
                account.getAccountNumber(),
                account.getAgency(),
                account.getBalance(),
                account.getType(),
                primaryHolder.getCustomer().getName()   // 6º argumento
        );
    }

    public List<AccountHolderResponseDTO> findHoldersByAccount(Long accountId) {
        return accountHolderRepository.findByAccountId(accountId)
                .stream()
                .map(h -> new AccountHolderResponseDTO(
                        h.getId(),
                        h.getCustomer().getId(),
                        h.getCustomer().getName(),
                        h.getHolderType(),
                        h.getMandateType()))
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponseDTO findAccountById(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        AccountHolder primary = account.getHolders().stream()
                .filter(h -> h.getHolderType() == HolderType.PRIMARY)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Conta sem titular primário: " + accountId));

        return toDto(account, primary);
    }
}