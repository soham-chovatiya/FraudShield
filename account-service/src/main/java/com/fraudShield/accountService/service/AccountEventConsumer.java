package com.fraudShield.accountService.service;

// transactionService---> apache kafka--> fraud detection---> rollback and again transaction
// transactionService  publish event Transaction.Intitited and that event consumed by AccountConsumerit's hit the method Deduct balance, credit, receiver, refund implemented by AccountService

public class AccountEventConsumer {
}
