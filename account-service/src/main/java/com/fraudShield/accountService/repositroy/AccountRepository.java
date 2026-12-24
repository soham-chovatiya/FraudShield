package com.fraudShield.accountService.repositroy;

import com.fraudShield.accountService.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, String> {

    boolean existsByEmail(String Email);

    boolean existsByAccountNumber(String accountNumber);

    // Optional<Account>: Account object મળી પણ શકે અને ન પણ મળે તે situation safely handle કરવા માટે ઉપયોગ થાય છે. Account ન મળે તો Optional.empty() return થાય છે, સીધું null નહીં.
    Optional<Account> findByAccountNumber(String accountNumber);
}
