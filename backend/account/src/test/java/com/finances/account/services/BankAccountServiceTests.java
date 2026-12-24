package com.finances.account.services;

import com.finances.account.components.respositories.BankAccountRepository;
import com.finances.account.components.services.BankAccountService;
import com.finances.account.exceptions.BankAccountNotFoundException;
import com.finances.account.models.BankAccount;
import com.finances.account.models.dtos.BankAccountDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@ExtendWith(MockitoExtension.class) // initialize mockito annotations
public class BankAccountServiceTests {
    @Mock
    private BankAccountRepository bankAccountRepository;

    @InjectMocks
    private BankAccountService bankAccountService;

    @Test
    void getBankAccounts_whenBankAccountsExists_returnsValidDTO() {

        BankAccount bankAccount1 = new BankAccount();
        BankAccount bankAccount2 = new BankAccount();
        BankAccount bankAccount3 = new BankAccount();

        bankAccount1.setName("Chase Bank");
        bankAccount2.setName("Capital One");
        bankAccount3.setName("American Express");

        // setup repository mock behavior
        when(bankAccountRepository.findAll())
                .thenReturn(List.of(bankAccount1, bankAccount2, bankAccount3));

        List<BankAccountDTO.Response> result = bankAccountService.getBankAccounts();

        // assertions about the results
        assertEquals(3, result.size());
        assertEquals("Chase Bank", result.get(0).name());
        assertEquals("Capital One", result.get(1).name());
        assertEquals("American Express", result.get(2).name());

        verify(bankAccountRepository).findAll();
    }

    @Test
    void getBankAccounts_whenBankAccountsDontExists_returnsValidDTO() {
        // setup repository mock behavior
        when(bankAccountRepository.findAll())
                .thenReturn(List.of());

        List<BankAccountDTO.Response> result = bankAccountService.getBankAccounts();

        // assertions about the results
        assertTrue(result.isEmpty());

        verify(bankAccountRepository).findAll();
    }

    @Test
    void getBankAccountById_whenAccountDoesNotExist_throwsBankAccountNotFoundException() {
        UUID invalidId = UUID.fromString("00000000-0000-0000-0000-000000000000");

        // simulate the repository returning nothing
        when(bankAccountRepository.findById(invalidId))
                .thenReturn(Optional.empty());

        assertThrows(BankAccountNotFoundException.class,
                () -> bankAccountService.getBankAccountById(invalidId));

        verify(bankAccountRepository).findById(invalidId);
    }

    @Test
    void getBankAccountById_whenIdIsValid_returnsValidDTO() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000000");
        BankAccount account = new BankAccount();
        account.setName("Chase Bank");
        account.setId(id);

        when(bankAccountRepository.findById(id))
                .thenReturn(Optional.of(account));

        BankAccountDTO.Response result = bankAccountService.getBankAccountById(id);

        assertEquals(id, result.id());
        assertEquals("Chase Bank", result.name());
    }
}
