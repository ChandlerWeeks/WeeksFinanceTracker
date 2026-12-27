package com.finances.account.models;

import com.finances.account.models.dtos.TransactionDTO;
import com.finances.account.utils.Currencies;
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
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "bank_account_id")
    private BankAccount bankAccount;

    private LocalDateTime transactionDate;

    @Enumerated(EnumType.STRING)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    private TransactionCategory category;

    @Enumerated(EnumType.STRING)
    private Currencies currency;

    private int amount; // in cents

    public Transaction(BankAccount bankAccount, LocalDateTime transactionDate,
                       TransactionType type, TransactionCategory category,
                       Currencies currency, int amount) {
        this.bankAccount = bankAccount;
        this.transactionDate = transactionDate;
        this.type = type;
        this.category = category;
        this.currency = currency;
        this.amount = amount;
    }

    // Does a DTO match an object
    boolean equals(TransactionDTO.Response response) {
        return (response.accountID() == getBankAccount().getId()) && (response.amount() == getAmount())
                && (response.category() == getCategory())
                && (response.currency() == getCurrency())
                && (response.id() == getId())
                && (response.transactionDate()) == getTransactionDate()
                && (response.type() == getType());
    }
}
