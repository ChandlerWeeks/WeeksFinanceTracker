package com.finances.account.components.respositories;

import com.finances.account.models.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    @Override
    List<Transaction> findAll();
}
