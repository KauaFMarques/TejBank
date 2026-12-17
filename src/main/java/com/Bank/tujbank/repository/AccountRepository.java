package com.Bank.tujbank.repository;

import com.Bank.tujbank.enums.AccountStatus;
import com.Bank.tujbank.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByAccountNumber(String accountNumber);

    @Query("SELECT COUNT(ah) > 0 FROM AccountHolder ah WHERE ah.account.id = :accountId AND ah.customer.email = :email")
    boolean existsByAccountIdAndCustomerEmail(@Param("accountId") Long accountId, @Param("email") String email);


    List<Account> findByStatus(AccountStatus status);
}
