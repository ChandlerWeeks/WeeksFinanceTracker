package com.finances.transaction.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

import com.finances.transaction.utils.TransactionType;

@Entity
@Getter
@Setter
@Table(name = "transactions")
@AllArgsConstructor
@NoArgsConstructor
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private final UUID id;
    private final UUID userId;

    private final LocalDateTime transactionDate;

    @Enumerated(EnumType.STRING)
    private final TransactionType type;

    private final int amount; // in cents
    private final String currency;
    private final String category;
}
