package com.finances.account.services;

import com.finances.account.components.respositories.BankAccountRepository;
import com.finances.account.components.respositories.TransactionRepository;
import com.finances.account.components.services.TransactionService;
import com.finances.account.exceptions.BankAccountNotFoundException;
import com.finances.account.exceptions.TransactionNotFoundException;
import com.finances.account.models.BankAccount;
import com.finances.account.models.Transaction;
import com.finances.account.models.dtos.TransactionDTO;
import com.finances.account.utils.Currencies;
import com.finances.account.utils.TransactionCategory;
import com.finances.account.utils.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class) // initialize mockito annotations
class TransactionServiceTests {
    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private BankAccountRepository bankAccountRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Captor
    private ArgumentCaptor<Transaction> transactionCaptor;

    @Test
    void findFilteredTransactions_returnsAllTransactions_WhenNoFilterArgumentIsProvided() {
        // Fake dataset
        // Fake Bank Account (yay)
        BankAccount bankAccount = new BankAccount();
        bankAccount.setId(UUID.fromString("00000000-0000-0000-0000-000000000000"));
        bankAccount.setName("Chase Bank");

        // 3 Fake Transactions
        Transaction transaction1 = new Transaction(bankAccount, LocalDateTime.now(), TransactionType.DEPOSIT, TransactionCategory.GROCERIES, Currencies.USD, 92299);
        Transaction transaction2 = new Transaction(bankAccount, LocalDateTime.now(), TransactionType.WITHDRAW, TransactionCategory.SHOPPING, Currencies.USD, 123789);
        Transaction transaction3 = new Transaction(bankAccount, LocalDateTime.parse("2026-11-25T21:40:00"), TransactionType.DEPOSIT, TransactionCategory.OTHER, Currencies.USD, 5841);

        when(transactionRepository.findAll())
                .thenReturn(List.of(transaction1, transaction2, transaction3));

        List<TransactionDTO.Response> transactionResponseList = transactionService.findFilteredTransactions(null, null);

        assertEquals(3, transactionResponseList.size());
        assertEquals(bankAccount.getId(), transactionResponseList.getFirst().accountID());
        assertEquals(transaction1.getAmount(), transactionResponseList.get(0).amount());
        assertEquals(transaction2.getAmount(), transactionResponseList.get(1).amount());
        assertEquals(transaction3.getAmount(), transactionResponseList.get(2).amount());

        verify(transactionRepository).findAll();
    }

    @Test
    void findFilteredTransactions_returnsDeposits_WhenFilteredToDeposits() {
        // Fake dataset
        // Fake Bank Account (yay)
        BankAccount bankAccount = new BankAccount();
        bankAccount.setId(UUID.fromString("00000000-0000-0000-0000-000000000000"));
        bankAccount.setName("Chase Bank");

        // 3 Fake Transactions
        Transaction transaction1 = new Transaction(bankAccount, LocalDateTime.now(), TransactionType.DEPOSIT, TransactionCategory.GROCERIES, Currencies.USD, 92299);
        Transaction transaction2 = new Transaction(bankAccount, LocalDateTime.now(), TransactionType.WITHDRAW, TransactionCategory.SHOPPING, Currencies.USD, 123789);
        Transaction transaction3 = new Transaction(bankAccount, LocalDateTime.parse("2026-11-25T21:40:00"), TransactionType.DEPOSIT, TransactionCategory.OTHER, Currencies.USD, 5841);

        when(transactionRepository.findAll())
                .thenReturn(List.of(transaction1, transaction2, transaction3));

        List<TransactionDTO.Response> transactionResponseList = transactionService.findFilteredTransactions(null, TransactionType.DEPOSIT);

        assertEquals(2, transactionResponseList.size());
        assertEquals(bankAccount.getId(), transactionResponseList.getFirst().accountID());
        assertEquals(transaction1.getAmount(), transactionResponseList.get(0).amount());
        assertEquals(transaction3.getAmount(), transactionResponseList.get(1).amount());

        verify(transactionRepository).findAll();
    }

    @Test
    void findFilteredTransactions_returnsWithdraws_WhenFilteredToWithdraws() {
        // Fake dataset
        // Fake Bank Account (yay)
        BankAccount bankAccount = new BankAccount();
        bankAccount.setId(UUID.fromString("00000000-0000-0000-0000-000000000000"));
        bankAccount.setName("Chase Bank");

        // 3 Fake Transactions
        Transaction transaction1 = new Transaction(bankAccount, LocalDateTime.now(), TransactionType.DEPOSIT, TransactionCategory.GROCERIES, Currencies.USD, 92299);
        Transaction transaction2 = new Transaction(bankAccount, LocalDateTime.now(), TransactionType.WITHDRAW, TransactionCategory.SHOPPING, Currencies.USD, 123789);
        Transaction transaction3 = new Transaction(bankAccount, LocalDateTime.parse("2026-11-25T21:40:00"), TransactionType.DEPOSIT, TransactionCategory.OTHER, Currencies.USD, 5841);

        when(transactionRepository.findAll())
                .thenReturn(List.of(transaction1, transaction2, transaction3));

        List<TransactionDTO.Response> transactionResponseList = transactionService.findFilteredTransactions(null, TransactionType.WITHDRAW);

        assertEquals(1, transactionResponseList.size());
        assertEquals(bankAccount.getId(), transactionResponseList.getFirst().accountID());
        assertEquals(transaction2.getAmount(), transactionResponseList.get(0).amount());

        verify(transactionRepository).findAll();
    }

    @Test
    void findFilteredTransactions_returnsNoTransactions_whenNoneExist() {
        when(transactionRepository.findAll())
                .thenReturn(List.of());

        List<TransactionDTO.Response> transactionResponseList = transactionService.findFilteredTransactions(null, null);

        assertEquals(0, transactionResponseList.size());

        verify(transactionRepository).findAll();
    }

    @Test
    void findFilteredTransactions_returnsAllTransactionsInMonth_WhenFilteredToMonth() {
        // Fake dataset
        // Fake Bank Account (yay)
        BankAccount bankAccount = new BankAccount();
        bankAccount.setId(UUID.fromString("00000000-0000-0000-0000-000000000000"));
        bankAccount.setName("Chase Bank");

        // 3 Fake Transactions
        Transaction transaction1 = new Transaction(bankAccount, LocalDateTime.parse("2026-12-25T21:40:00"), TransactionType.DEPOSIT, TransactionCategory.GROCERIES, Currencies.USD, 92299);
        Transaction transaction2 = new Transaction(bankAccount, LocalDateTime.parse("2026-12-25T21:40:00"), TransactionType.WITHDRAW, TransactionCategory.SHOPPING, Currencies.USD, 123789);
        Transaction transaction3 = new Transaction(bankAccount, LocalDateTime.parse("2026-11-25T21:40:00"), TransactionType.DEPOSIT, TransactionCategory.OTHER, Currencies.USD, 5841);

        when(transactionRepository.findAll())
                .thenReturn(List.of(transaction1, transaction2, transaction3));

        List<TransactionDTO.Response> transactionResponseList = transactionService.findFilteredTransactions(YearMonth.parse("2026-12"), null);

        assertEquals(2, transactionResponseList.size());
        assertEquals(transaction1.getAmount(), transactionResponseList.get(0).amount());
        assertEquals(transaction2.getAmount(), transactionResponseList.get(1).amount());

        verify(transactionRepository).findAll();
    }

    @Test
    void findFilteredTransactions_returnsAllWithdrawsInMonth_WhenFilteredToMonthAndDeposits() {
        // Fake dataset
        // Fake Bank Account (yay)
        BankAccount bankAccount = new BankAccount();
        bankAccount.setId(UUID.fromString("00000000-0000-0000-0000-000000000000"));
        bankAccount.setName("Chase Bank");

        // 3 Fake Transactions
        Transaction transaction1 = new Transaction(bankAccount, LocalDateTime.parse("2026-12-25T21:40:00"), TransactionType.DEPOSIT, TransactionCategory.GROCERIES, Currencies.USD, 92299);
        Transaction transaction2 = new Transaction(bankAccount, LocalDateTime.parse("2026-12-25T21:40:00"), TransactionType.WITHDRAW, TransactionCategory.SHOPPING, Currencies.USD, 123789);
        Transaction transaction3 = new Transaction(bankAccount, LocalDateTime.parse("2026-11-25T21:40:00"), TransactionType.DEPOSIT, TransactionCategory.OTHER, Currencies.USD, 5841);

        when(transactionRepository.findAll())
                .thenReturn(List.of(transaction1, transaction2, transaction3));

        List<TransactionDTO.Response> transactionResponseList = transactionService.findFilteredTransactions(YearMonth.parse("2026-12"), TransactionType.DEPOSIT);

        assertEquals(1, transactionResponseList.size());
        assertEquals(transaction1.getAmount(), transactionResponseList.getFirst().amount());

        verify(transactionRepository).findAll();
    }

    @Test
    void findFilteredTransactions_returnsEmptyDTOList_whenFiltersHaveNoMatches() {
        // Fake dataset
        // Fake Bank Account (yay)
        BankAccount bankAccount = new BankAccount();
        bankAccount.setId(UUID.fromString("00000000-0000-0000-0000-000000000000"));
        bankAccount.setName("Chase Bank");

        // 3 Fake Transactions
        Transaction transaction1 = new Transaction(bankAccount, LocalDateTime.parse("2026-12-25T21:40:00"), TransactionType.DEPOSIT, TransactionCategory.GROCERIES, Currencies.USD, 92299);
        Transaction transaction2 = new Transaction(bankAccount, LocalDateTime.parse("2026-12-25T21:40:00"), TransactionType.WITHDRAW, TransactionCategory.SHOPPING, Currencies.USD, 123789);
        Transaction transaction3 = new Transaction(bankAccount, LocalDateTime.parse("2026-11-25T21:40:00"), TransactionType.DEPOSIT, TransactionCategory.OTHER, Currencies.USD, 5841);

        when(transactionRepository.findAll())
                .thenReturn(List.of(transaction1, transaction2, transaction3));

        List<TransactionDTO.Response> transactionResponseList = transactionService.findFilteredTransactions(YearMonth.parse("2026-11"), TransactionType.WITHDRAW);

        assertEquals(0, transactionResponseList.size());

        verify(transactionRepository).findAll();
    }

    @Test
    void findTransactionById_getsCorrectTransaction() {
        // Fake dataset
        // Fake Bank Account (yay)
        BankAccount bankAccount = new BankAccount();
        bankAccount.setId(UUID.fromString("00000000-0000-0000-0000-000000000000"));
        bankAccount.setName("Chase Bank");

        // 3 Fake Transactions
        Transaction transaction1 = new Transaction(bankAccount, LocalDateTime.parse("2026-12-25T21:40:00"), TransactionType.DEPOSIT, TransactionCategory.GROCERIES, Currencies.USD, 92299);

        UUID uuid1 = UUID.fromString("00000000-0000-0000-0000-000000000001");

        transaction1.setId(uuid1);

        when(transactionRepository.findById(uuid1))
                .thenReturn(Optional.of(transaction1));

        TransactionDTO.Response response = transactionService.findTransactionById(uuid1);

        assertEquals(uuid1, response.id());
        assertEquals(92299, response.amount());

        verify(transactionRepository).findById(uuid1);
    }

    @Test
    void findTransactionById_throwsError_whenIDIsInvalid() {
        UUID uuid1 = UUID.fromString("00000000-0000-0000-0000-000000000001");

        when(transactionRepository.findById(any(UUID.class)))
                .thenReturn(Optional.empty());

        assertThrows(TransactionNotFoundException.class,
                () ->  transactionService.findTransactionById(uuid1));
    }

    @Test
    void addWithdrawTransaction_createsAWithdrawSuccessfully() {
        BankAccount bankAccount = new BankAccount();
        bankAccount.setId(UUID.fromString("00000000-0000-0000-0000-000000000000"));
        bankAccount.setName("Chase Bank");

        TransactionDTO.Request req = new TransactionDTO.Request(
                1212,
                LocalDateTime.parse("2026-12-25T21:40:00"),
                TransactionCategory.HOUSING,
                Currencies.USD,
                UUID.fromString("00000000-0000-0000-0000-000000000000")
        );

        when(bankAccountRepository.findById(UUID.fromString("00000000-0000-0000-0000-000000000000")))
                .thenReturn(Optional.of(bankAccount));

        transactionService.addWithdrawTransaction(req);

        verify(transactionRepository).save(transactionCaptor.capture());

        Transaction capturedTransaction = transactionCaptor.getValue();

        assertEquals(1212, capturedTransaction.getAmount());
        assertEquals(TransactionType.WITHDRAW, capturedTransaction.getType());
        assertEquals(TransactionCategory.HOUSING, capturedTransaction.getCategory());
        assertEquals(Currencies.USD, capturedTransaction.getCurrency());
        assertEquals(LocalDateTime.parse("2026-12-25T21:40:00"), capturedTransaction.getTransactionDate());
        assertEquals(bankAccount, capturedTransaction.getBankAccount());
    }

    @Test
    void addDepositTransaction_createsADepositSuccessfully() {
        BankAccount bankAccount = new BankAccount();
        bankAccount.setId(UUID.fromString("00000000-0000-0000-0000-000000000000"));
        bankAccount.setName("Chase Bank");

        TransactionDTO.Request req = new TransactionDTO.Request(
                1212,
                LocalDateTime.parse("2026-12-25T21:40:00"),
                TransactionCategory.HOUSING,
                Currencies.USD,
                UUID.fromString("00000000-0000-0000-0000-000000000000")
        );

        when(bankAccountRepository.findById(UUID.fromString("00000000-0000-0000-0000-000000000000")))
                .thenReturn(Optional.of(bankAccount));

        transactionService.addDepositTransaction(req);

        verify(transactionRepository).save(transactionCaptor.capture());

        Transaction capturedTransaction = transactionCaptor.getValue();

        assertEquals(1212, capturedTransaction.getAmount());
        assertEquals(TransactionType.DEPOSIT, capturedTransaction.getType());
        assertEquals(TransactionCategory.HOUSING, capturedTransaction.getCategory());
        assertEquals(Currencies.USD, capturedTransaction.getCurrency());
        assertEquals(LocalDateTime.parse("2026-12-25T21:40:00"), capturedTransaction.getTransactionDate());
        assertEquals(bankAccount, capturedTransaction.getBankAccount());
    }

    @Test
    void addDepositTransaction_withInvalidAccount_returnsError() {
        TransactionDTO.Request req = new TransactionDTO.Request(
                1212,
                LocalDateTime.parse("2026-12-25T21:40:00"),
                TransactionCategory.HOUSING,
                Currencies.USD,
                UUID.fromString("00000000-0000-0000-0000-000000000001")
        );

        when(bankAccountRepository.findById(any(UUID.class)))
                .thenReturn(Optional.empty());

        assertThrows(BankAccountNotFoundException.class,
                () -> transactionService.addDepositTransaction(req));
    }

    @Test
    void addWithdrawTransaction_withInvalidAccount_returnsError() {
        TransactionDTO.Request req = new TransactionDTO.Request(
                1212,
                LocalDateTime.parse("2026-12-25T21:40:00"),
                TransactionCategory.HOUSING,
                Currencies.USD,
                UUID.fromString("00000000-0000-0000-0000-000000000001")
        );

        when(bankAccountRepository.findById(any(UUID.class)))
                .thenReturn(Optional.empty());

        assertThrows(BankAccountNotFoundException.class,
                () -> transactionService.addWithdrawTransaction(req));
    }
}
