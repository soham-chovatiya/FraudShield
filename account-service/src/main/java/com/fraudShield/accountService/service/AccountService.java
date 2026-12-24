package com.fraudShield.accountService.service;

import  com.fraudShield.accountService.entity.Account;
import com.fraudShield.accountService.dto.AccountResponse;
import com.fraudShield.accountService.dto.CreateAccountRequest;
import com.fraudShield.accountService.entity.AccountStatus;
import com.fraudShield.accountService.entity.AccountType;
import com.fraudShield.accountService.repositroy.AccountRepository;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;

@Service 
@Slf4j
@RequiredArgsConstructor

public class AccountService {

    private final AccountRepository accountRepository;

    private  static SecureRandom secureRandom = new SecureRandom();  

    public AccountResponse createAccount(CreateAccountRequest request){

        log.info("Creating account for: {}", request.getEmail());
  

        if(accountRepository.existsByEmail(request.getEmail())){
            throw new RuntimeException("Account already exists for email: " + request.getEmail());
        }



        Account account = new Account();

        account.setAccountHolderName(request.getAccountHolderName());
        account.setEmail(request.getEmail());
        account.setPhone(request.getPhone());
        account.setAccountType(request.getAccountType());
        account.setAccountStatus(AccountStatus.ACTIVE);
        account.setBalance(request.getInitialDeposit());
        account.setAccountNumber(generateAccountNumber()); 
        
        account.setDailyTransactionLimit(
           request.getAccountType() == AccountType.SAVINGS
                   ? new BigDecimal("100000")
                   :  new BigDecimal("500000") 

        );  
        Account savedAccount = accountRepository.save(account); 
        log.info("Account Created: {}", savedAccount.getAccountNumber());

        return  mapToResponse(savedAccount);  
    }

    private  String generateAccountNumber(){

        String accountNumber;

        do {
            
                long number = secureRandom.nextLong(1_000_000_000_000L);

                accountNumber = String.format("%012d", number);
                

        }while (accountRepository.existsByAccountNumber(accountNumber));{

            return accountNumber;

        }


    }
    private AccountResponse mapToResponse(Account account){

        AccountResponse response = new AccountResponse();

        response.setId(account.getId());
        response.setAccountNumber(account.getAccountNumber());
        response.setAccountHolderName(account.getAccountHolderName());
        response.setEmail(account.getEmail());
        response.setPhone(account.getPhone());
        response.setAccountType(account.getAccountType());
        response.setAccountStatus(account.getAccountStatus());
        response.setBalance(account.getBalance());
        response.setDailyTransactionLimit(account.getDailyTransactionLimit());
        response.setCreatedAt(account.getCreatedAt());

        return response;
    }



    /*
      get Account ---> by account number
    */
    public  AccountResponse getAccount(String accountNumber){

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() ->new RuntimeException("Account not found"));

        return mapToResponse(account);
    }



       /*
      get AccountBalance ---> called by Fraud Detection Service
    */
    public  BigDecimal getBalance(String accountNumber){

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() ->new RuntimeException("Account not found"));

        return account.getBalance();
    }



    /*
    blockAccount ---> called by Fraud Detection Service via Kafka
     */
    public void blockAccount(String accountNumber){

        log.info("Blocking Account: {}", accountNumber);
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() ->new RuntimeException("Account not found"));

        account.setAccountStatus(AccountStatus.BLOCKED);
        accountRepository.save(account);
        log.info("Account Blocked:{}", accountNumber);
    }



    /*
    deduct ba;ance from senderAccount and called by TransactionService
     */
    public void deductBalance(String accountNumber, BigDecimal amount){

        log.info("Deducting Account: {} from Account: {}", amount, accountNumber);
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() ->new RuntimeException("Account not found"));

        // check status
        if(account.getAccountStatus() != AccountStatus.ACTIVE){
            throw new RuntimeException("Account is not Active: " + accountNumber);
        }

        // check Balance
        if (account.getBalance().compareTo(amount) < 0){
            throw new RuntimeException("Insufficient Funds for account: " + accountNumber);
        }
        account.setBalance(account.getBalance().subtract(amount)); // subtract(), BigDecimal નો built-in method છે.
        accountRepository.save(account);

        log.info("Balance is Updated. New Balance: {}", account.getBalance());
    }


    /*
    Credit balance called by TransactionService via kafka
     */
    public void creditBalance(String accountNumber, BigDecimal amount){

        log.info("Crediting Account: {} to Account: {}", amount, accountNumber);

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() ->new RuntimeException("Account not found"));

        account.setBalance(account.getBalance().add(amount)); // subtract(), BigDecimal નો built-in method છે.
        accountRepository.save(account);

        log.info("Balance is Credited. New Balance: {}", account.getBalance());
    }


}
