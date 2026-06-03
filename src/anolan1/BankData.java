package anolan1;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Andre Lang
 * @username anolan-1
 *
 * Plain data container used for JSON serialization/deserialization with Gson.
 * Collects all bank data into simple POJOs to avoid serializing the full object graph.
 */
public class BankData {
    private List<CustomerData> customers;
    private int nextAccountId;

    public BankData() {
        this.customers = new ArrayList<>();
        this.nextAccountId = 1001;
    }

    public List<CustomerData> getCustomers() {
        return customers;
    }

    public void setCustomers(List<CustomerData> customers) {
        this.customers = customers;
    }

    public int getNextAccountId() {
        return nextAccountId;
    }

    public void setNextAccountId(int nextAccountId) {
        this.nextAccountId = nextAccountId;
    }

    // ---- Inner data classes ----

    public static class CustomerData {
        private String personalNumber;
        private String name;
        private String surname;
        private List<AccountData> accounts;

        public CustomerData() {
            this.accounts = new ArrayList<>();
        }

        public String getPersonalNumber() { return personalNumber; }
        public void setPersonalNumber(String personalNumber) { this.personalNumber = personalNumber; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getSurname() { return surname; }
        public void setSurname(String surname) { this.surname = surname; }
        public List<AccountData> getAccounts() { return accounts; }
        public void setAccounts(List<AccountData> accounts) { this.accounts = accounts; }
    }

    public static class AccountData {
        private int accountId;
        private String accountType; // "SavingsAccount" or "CreditAccount"
        private BigDecimal balance;
        private boolean freeWithdrawalUsed;
        private List<TransactionData> transactions;

        public AccountData() {
            this.transactions = new ArrayList<>();
        }

        public int getAccountId() { return accountId; }
        public void setAccountId(int accountId) { this.accountId = accountId; }
        public String getAccountType() { return accountType; }
        public void setAccountType(String accountType) { this.accountType = accountType; }
        public BigDecimal getBalance() { return balance; }
        public void setBalance(BigDecimal balance) { this.balance = balance; }
        public boolean isFreeWithdrawalUsed() { return freeWithdrawalUsed; }
        public void setFreeWithdrawalUsed(boolean freeWithdrawalUsed) { this.freeWithdrawalUsed = freeWithdrawalUsed; }
        public List<TransactionData> getTransactions() { return transactions; }
        public void setTransactions(List<TransactionData> transactions) { this.transactions = transactions; }
    }

    public static class TransactionData {
        private LocalDateTime timestamp;
        private BigDecimal amount;
        private BigDecimal balanceAfter;

        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public BigDecimal getBalanceAfter() { return balanceAfter; }
        public void setBalanceAfter(BigDecimal balanceAfter) { this.balanceAfter = balanceAfter; }
    }
}