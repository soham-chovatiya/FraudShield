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

@Service // business logic
// if suppose i write @Service treated as a restcontroller like @GETmapping, PSTmapping then what does?
    /*
    આ class Spring IoC Container માં Bean તરીકે register થશે, પરંતુ સામાન્ય રીતે /students REST API તરીકે કામ નહીં કરે.
    શા માટે?
    Spring MVC request mapping શોધતી વખતે @Controller અથવા @RestController પ્રકારની classes ને handler તરીકે ઓળખે છે. માત્ર @Service હોવાથી class REST Controller બનતી નથી
    .
     */

@Slf4j
@RequiredArgsConstructor

public class AccountService { // mange Account request Response

    private final AccountRepository accountRepository;

    private  static SecureRandom secureRandom = new SecureRandom();  // to Generate AccountNumber This class provides a cryptographically strong random number generator (RNG).
    //SecureRandom Java ની class છે, જે secure random numbers generate કરે છે.

    public AccountResponse createAccount(CreateAccountRequest request){

        log.info("Creating account for: {}", request.getEmail());
        /*
        {} ને Placeholder કહેવામાં આવે છે. {} ની જગ્યાએ Creating account ની value print થશે.
          ધાર કે તારા savedAccount object માં આ values છે:
            savedAccount.setId(101L);
            savedAccount.setAccountNumber("ACC12345");
            savedAccount.setBalance(new BigDecimal("50000"));

                અને તું log કરે છે:
                log.info("Account Created: {}", savedAccount);


                તો output અંદાજે આવો આવશે (જો toString() યોગ્ય રીતે generate થયું હોય):
                INFO Account Created: Account(
                    id=101,
                    accountNumber=ACC12345,
                    balance=50000
                )
         */

        if(accountRepository.existsByEmail(request.getEmail())){
            throw new RuntimeException("Account already exists for email: " + request.getEmail());
        }

        /*
        Account account = Account.builder()
                .accountHolderName();
                if we annoted @Builder at the class Account
         */

        Account account = new Account();

        account.setAccountHolderName(request.getAccountHolderName());
        account.setEmail(request.getEmail());
        account.setPhone(request.getPhone());
        account.setAccountType(request.getAccountType());
        account.setAccountStatus(AccountStatus.ACTIVE);
        account.setBalance(request.getInitialDeposit());
        account.setAccountNumber(generateAccountNumber()); // i can not like do this account.getAccountNumber() so we generate the accountNumber
        /*
        account number is unique and 12 digit must be so we need to seperate logic
         */

        /*
        saving Account setDailyTransactionLimit will be 100,000
        current and fixDeposit Account setDailyTransactionLimit will be 500,000
         */
        account.setDailyTransactionLimit(
           request.getAccountType() == AccountType.SAVINGS
                   ? new BigDecimal("100000")
                   :  new BigDecimal("500000") // Java માં Ternary Operator (? :)

        );  // depends on Accounttype in Enum class

        Account savedAccount = accountRepository.save(account); // database ma store kare 6e .
        log.info("Account Created: {}", savedAccount.getAccountNumber());

        return  mapToResponse(savedAccount);  // convert it empty account into saved account
    }

    // Generate unique 12 digit number
    private  String generateAccountNumber(){

        String accountNumber;

        do {
            /*
            અહીં 1_000_000_000_000L એ maximum upper limit છે.
            આ method 0 થી લઈને 999,999,999,999 સુધીનો random number આપે છે.
             */
                long number = secureRandom.nextLong(1_000_000_000_000L);

                accountNumber = String.format("%012d", number);
                /*
                            ફક્ત 12-digit number જ નથી આપતી. તે 0 થી 999,999,999,999 સુધી કોઈપણ number આપી શકે છે.
                             એટલે 1, 2, 10, 12345 જેવા નાના numbers પણ આવી શકે છે.
                             output: 000000012345
                             Part	Meaning
                                %	    Formatting શરૂ કરે છે
                                0	    ખાલી જગ્યા હોય તો આગળ zero ઉમેરે છે
                                12	કુલ 12 characters રાખે છે
                                d	    Decimal integer number
                 */

                //long a = 10_000_0000L; or 10000000L// Valid
              //int b = 10_000_0000;   // Valid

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
