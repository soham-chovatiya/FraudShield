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

@RequestMapping("api/v1/accounts")
@Slf4j



@RequiredArgsConstructor 
public class AccountController {

    private final AccountService accountService;


    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request){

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

    @PutMapping("/{accountNumber/block}") 
    public ResponseEntity<String> blockAccount(@PathVariable String accountNumber){

        accountService.blockAccount(accountNumber);

        return ResponseEntity.ok("Account blocked Successfully");

    }


    @PutMapping("/{accountNumber/deduct")
    public ResponseEntity<String> deductBalance(@PathVariable String accountNumber, @RequestParam BigDecimal amount){ 

        accountService.deductBalance(accountNumber, amount);

        return  ResponseEntity.ok("Balance  deducted Successfully");


    }



    @PutMapping("/{accountNumber/credit")
    public ResponseEntity<String> creditBalance(@PathVariable String accountNumber,  @RequestParam BigDecimal amount){

        accountService.creditBalance(accountNumber, amount);  //creditBalance(accountNumber, amount) is A AccountService class methods and its parameters

        return ResponseEntity.ok("Balance credited Successfully");

    }

}
