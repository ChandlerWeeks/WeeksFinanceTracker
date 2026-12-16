package com.finances.account.models;

import com.finances.account.utils.TransactionCategory;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

import com.finances.account.utils.TransactionType;

@Entity
@Getter
@Setter
@Table(name = "transactions")
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private final UUID id;

    @ManyToOne
    @JoinColumn(name = "bank_account_id")
    private final BankAccount account;

    private final LocalDateTime transactionDate;

    @Enumerated(EnumType.STRING)
    private final TransactionType type;

    @Enumerated(EnumType.STRING)
    private final TransactionCategory category;

    private final int amount; // in cents
    private final String currency;
}
