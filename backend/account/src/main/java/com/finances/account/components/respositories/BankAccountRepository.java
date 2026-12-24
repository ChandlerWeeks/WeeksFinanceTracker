package com.finances.account.components.respositories;

import com.finances.account.models.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BankAccountRepository extends JpaRepository<BankAccount, UUID> {
    @Override
    List<BankAccount> findAll();
}
