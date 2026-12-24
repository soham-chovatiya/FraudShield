package com.fraudShield.accountService.controller;

import com.fraudShield.accountService.dto.AccountResponse;
import com.fraudShield.accountService.dto.CreateAccountRequest;
import com.fraudShield.accountService.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.GenericDeclaration;
import java.math.BigDecimal;

@RestController
/*@RestController → API Management
- HTTP requests handle કરે છે.
- @GetMapping, @PostMapping, @PutMapping, @DeleteMapping define કરે છે.
- Request અને Response manage કરે છે.
if i write @Service then postman give me error 404 Not found
 */
@RequestMapping("api/v1/accounts")
@Slf4j

// Without @Slf4j: Logger object manually create કરવો પડે છે.  private static final Logger log =
//            LoggerFactory.getLogger(StudentService.class);
// With @Slf4j: Lombok automatically Logger object create કરે છે,
// જેથી આપણે સીધું log.info(), log.error() વગેરે use કરી શકીએ.

@RequiredArgsConstructor // @RequiredArgsConstructor  નો ઉપયોગ constructor automatically generate કરવા માટે થાય છે. આ Lombok annotation છે.
public class AccountController {

    private final AccountService accountService;

    // adding rhe end points like
    /*
        1. CreateAccount
        2.getAccount
        3.getBalance
        4.blockAccount

        then after
        Saga
         step 1
         5. deduct balance
         6. credit Balance
             credit receiver and credit sender

     */

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request){
        // @Valid: User દ્વારા મોકલેલા request data પર લગાવેલા
        // validation rules check કરવા માટે ઉપયોગ થાય છે.

        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createAccount(request));

    }
    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable String accountNumber){

        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.getAccount(accountNumber));

    }
    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<BigDecimal> getBalance(@PathVariable String accountNumber){

        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.getBalance(accountNumber));

    }

    @PutMapping("/{accountNumber/block}") // @PutMapping એ Spring Boot નું annotation છે. તેનો ઉપયોગ existing data update કરવા માટે HTTP PUT request handle કરવા થાય છે.
    public ResponseEntity<String> blockAccount(@PathVariable String accountNumber){

        accountService.blockAccount(accountNumber);

        return ResponseEntity.ok("Account blocked Successfully");

    }

    /*
    ** SAGA Step no.1  also called byTransactionService when transfer is initiated
     */

    @PutMapping("/{accountNumber/deduct")
    public ResponseEntity<String> deductBalance(@PathVariable String accountNumber, @RequestParam BigDecimal amount){  //   @RequestParamURL માંથી query parameter ની value મેળવવા માટે થાય છે. GET http://localhost:8080/student?name=Rahul

         // BigDecimal: Decimal values ને high precision સાથે store અને calculate કરવા માટે use થાય છે.
        //// Banking applications માં money calculations માટે double કરતાં BigDecimal વધુ reliable છે. if we use Long then its not provide in floating point

        accountService.deductBalance(accountNumber, amount);

        return  ResponseEntity.ok("Balance  deducted Successfully");


    }

    /*
     ** SAGA Step no.4  જરૂરી હોય તો અગાઉ થયેલા operations ને compensate (reverse) કરવા.  c
     *  also called byTransactionService
     *
     * create twi Sep. method creditReceiver and  refund creditSender  or will handle both in one that is credit balance handeled by transaction-service
     *
     * 1. fraud detected ---> refund sender (undo step 1)
     * 2. Transaction completed ---> Credit Receiver
     */

    @PutMapping("/{accountNumber/credit")
    public ResponseEntity<String> creditBalance(@PathVariable String accountNumber,  @RequestParam BigDecimal amount){

        accountService.creditBalance(accountNumber, amount);  //creditBalance(accountNumber, amount) is A AccountService class methods and its parameters

        return ResponseEntity.ok("Balance credited Successfully");

    }

}
