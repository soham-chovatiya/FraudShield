package com.fraudShield.accountService.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.kafka.shaded.com.google.protobuf.DescriptorProtos;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table (name = "Accounts") // Java Entity class ને Database ના કયા table સાથે connect કરવી તે જણાવવા માટે થાય છે.
@Data
@AllArgsConstructor
@NoArgsConstructor
// @Builder  //@Builder એ Lombok annotation છે, જેનો ઉપયોગ object બનાવવાની સરળ રીત આપવા માટે થાય છે. તેને Builder Pattern કહે છે.

public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    // IDENTITY: Database auto-increment થી 1, 2, 3 જેવી ID આપે છે; UUID: Database auto-increment Unique random-looking ID આપે છે, જેમ કે 550e8400-e29b-41d4-a716-446655440000.
    private String id;

    @Column(nullable = false, unique = true)
    private String accountNumber;

    @Column(nullable = false)
    private String accountHolderName;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType accountType; // savings account, currentAccount and depositAccount---> EnumClass

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus accountStatus; // active, block, flag  ---> EnumClass

    @Column(nullable = false,  precision =  15, scale = 2)
    private BigDecimal balance;

    @Column(nullable = false,  precision =  15, scale = 2) // // nullable=false એટલે NULL value allowed નથી, precision=15 એટલે કુલ 15 digits અને scale=2 એટલે decimal પછી 2 digits (Example: 9999999999999.99).
    private BigDecimal dailyTransactionLimit;

    @CreationTimestamp  // આનો ઉપયોગ Entity પહેલી વાર Database માં save થાય ત્યારે તેની creation date અને time automatically store કરવા માટે થાય છે.
    private LocalDateTime createdAt;

    @UpdateTimestamp // આનો ઉપયોગ Entity update થાય ત્યારે છેલ્લે ક્યારે update થયું હતું તે automatically store કરવા માટે થાય છે.
    private LocalDateTime updatedAt;

}
