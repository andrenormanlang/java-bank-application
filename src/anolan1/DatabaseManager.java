package anolan1;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Andre Lang
 * @username anolan-1
 *
 * Handles HSQLDB file-based database operations for the bank system.
 * Database is stored at data/anolan1/bank per the assignment specification.
 */
public class DatabaseManager {
    private static final Path DB_DIR = Path.of("data", "anolan1");
    private static final String DB_URL = "jdbc:hsqldb:file:data/anolan1/bank;create=true";
    private static final String DB_USER = "sa";
    private static final String DB_PASS = "";

    private Connection connection;

    /**
     * Opens (or creates) the database connection and ensures tables exist.
     */
    public DatabaseManager() throws SQLException {
        try {
            Class.forName("org.hsqldb.jdbc.JDBCDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("HSQLDB-drivrutin hittades inte: " + e.getMessage());
        }
        try {
            Files.createDirectories(DB_DIR);
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            connection.setAutoCommit(true);
            createTablesIfNeeded();
        } catch (Exception e) {
            throw new SQLException("Kunde inte ansluta till databasen: " + e.getMessage());
        }
    }

    /**
     * Creates database tables if they do not already exist.
     */
    private void createTablesIfNeeded() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS customers (" +
                "  personal_number VARCHAR(20) PRIMARY KEY," +
                "  name VARCHAR(100) NOT NULL," +
                "  surname VARCHAR(100) NOT NULL" +
                ")"
            );
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS accounts (" +
                "  account_id INTEGER PRIMARY KEY," +
                "  personal_number VARCHAR(20) NOT NULL," +
                "  account_type VARCHAR(20) NOT NULL," +
                "  balance DECIMAL(12,2) DEFAULT 0.00," +
                "  free_withdrawal_used BOOLEAN DEFAULT FALSE," +
                "  FOREIGN KEY (personal_number) REFERENCES customers(personal_number)" +
                ")"
            );
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS transactions (" +
                "  id INTEGER IDENTITY PRIMARY KEY," +
                "  account_id INTEGER NOT NULL," +
                "  timestamp TIMESTAMP NOT NULL," +
                "  amount DECIMAL(12,2) NOT NULL," +
                "  balance_after DECIMAL(12,2) NOT NULL," +
                "  FOREIGN KEY (account_id) REFERENCES accounts(account_id)" +
                ")"
            );
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS metadata (" +
                "  key VARCHAR(50) PRIMARY KEY," +
                "  value VARCHAR(50)" +
                ")"
            );
        }
    }

    /**
     * Saves all bank data (customers, accounts, transactions) to the database.
     */
    public void saveBankData(List<Customer> customers, int nextAccountId) throws SQLException {
        connection.setAutoCommit(false);
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("DELETE FROM transactions");
            stmt.executeUpdate("DELETE FROM accounts");
            stmt.executeUpdate("DELETE FROM customers");

            String insertCustomer = "INSERT INTO customers (personal_number, name, surname) VALUES (?, ?, ?)";
            String insertAccount = "INSERT INTO accounts (account_id, personal_number, account_type, balance, free_withdrawal_used) VALUES (?, ?, ?, ?, ?)";
            String insertTransaction = "INSERT INTO transactions (account_id, timestamp, amount, balance_after) VALUES (?, ?, ?, ?)";

            try (PreparedStatement psCustomer = connection.prepareStatement(insertCustomer);
                 PreparedStatement psAccount = connection.prepareStatement(insertAccount);
                 PreparedStatement psTrans = connection.prepareStatement(insertTransaction)) {

                for (Customer customer : customers) {
                    psCustomer.setString(1, customer.getPersonalNumber());
                    psCustomer.setString(2, customer.getName());
                    psCustomer.setString(3, customer.getSurname());
                    psCustomer.executeUpdate();

                    for (Account account : customer.getAccounts()) {
                        psAccount.setInt(1, account.getAccountId());
                        psAccount.setString(2, customer.getPersonalNumber());
                        psAccount.setString(3, account instanceof CreditAccount ? "CreditAccount" : "SavingsAccount");
                        psAccount.setBigDecimal(4, account.getBalance());

                        boolean freeWithdrawalUsed = false;
                        if (account instanceof SavingsAccount) {
                            freeWithdrawalUsed = ((SavingsAccount) account).isFreeWithdrawalUsed();
                        }
                        psAccount.setBoolean(5, freeWithdrawalUsed);
                        psAccount.executeUpdate();

                        // Save transactions using package-private helper
                        for (Transaction t : account.getRawTransactions()) {
                            psTrans.setInt(1, account.getAccountId());
                            psTrans.setObject(2, t.getTimestamp());
                            psTrans.setBigDecimal(3, t.getAmount());
                            psTrans.setBigDecimal(4, t.getBalanceAfter());
                            psTrans.executeUpdate();
                        }
                    }
                }
            }

            // Save nextAccountId in metadata table
            saveMetadata(nextAccountId);

            connection.commit();
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ignored) {
            }
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    /**
     * Loads all bank data from the database and reconstructs objects.
     * @return a Map with keys "customers" (List<Customer>), "nextAccountId" (int)
     */
    public Map<String, Object> loadBankData() throws SQLException {
        Map<String, Object> result = new LinkedHashMap<>();
        List<Customer> customers = new ArrayList<>();

        // Load customers
        String sqlCustomers = "SELECT personal_number, name, surname FROM customers ORDER BY personal_number";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sqlCustomers)) {

            while (rs.next()) {
                String pNo = rs.getString("personal_number");
                String name = rs.getString("name");
                String surname = rs.getString("surname");
                customers.add(new Customer(name, surname, pNo));
            }
        }

        // Load accounts for each customer
        String sqlAccounts = "SELECT account_id, personal_number, account_type, balance, free_withdrawal_used FROM accounts ORDER BY account_id";
        Map<String, List<Account>> customerAccounts = new LinkedHashMap<>();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sqlAccounts)) {

            while (rs.next()) {
                int accountId = rs.getInt("account_id");
                String pNo = rs.getString("personal_number");
                String accountType = rs.getString("account_type");
                BigDecimal balance = rs.getBigDecimal("balance");
                boolean freeWithdrawalUsed = rs.getBoolean("free_withdrawal_used");

                Account account;
                if ("CreditAccount".equals(accountType)) {
                    account = new CreditAccount(accountId);
                    ((CreditAccount) account).restoreState(balance);
                } else {
                    SavingsAccount sa = new SavingsAccount(accountId);
                    sa.restoreState(balance, freeWithdrawalUsed);
                    account = sa;
                }

                customerAccounts.computeIfAbsent(pNo, k -> new ArrayList<>()).add(account);
            }
        }

        // Assign accounts to customers
        for (Customer customer : customers) {
            List<Account> accounts = customerAccounts.get(customer.getPersonalNumber());
            if (accounts != null) {
                for (Account account : accounts) {
                    customer.addAccount(account);
                }
            }
        }

        // Load transactions for each account
        String sqlTransactions = "SELECT account_id, timestamp, amount, balance_after FROM transactions ORDER BY id";
        Map<Integer, List<Transaction>> accountTransactions = new LinkedHashMap<>();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sqlTransactions)) {

            while (rs.next()) {
                int accountId = rs.getInt("account_id");
                LocalDateTime timestamp = rs.getObject("timestamp", LocalDateTime.class);
                BigDecimal amount = rs.getBigDecimal("amount");
                BigDecimal balanceAfter = rs.getBigDecimal("balance_after");
                Transaction transaction = new Transaction(timestamp, amount, balanceAfter);
                accountTransactions.computeIfAbsent(accountId, k -> new ArrayList<>()).add(transaction);
            }
        }

        // Restore transactions into accounts using package-private helper
        for (Customer customer : customers) {
            for (Account account : customer.getAccounts()) {
                List<Transaction> transList = accountTransactions.get(account.getAccountId());
                if (transList != null && !transList.isEmpty()) {
                    account.restoreTransactions(transList);
                }
            }
        }

        // Load nextAccountId from metadata
        int nextAccountId = loadMetadata();

        result.put("customers", customers);
        result.put("nextAccountId", nextAccountId);
        return result;
    }

    /**
     * Checks if the database contains any customer data.
     */
    public boolean hasData() throws SQLException {
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM customers")) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /**
     * Removes all data from all tables.
     */
    public void clearAllData() throws SQLException {
        connection.setAutoCommit(false);
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("DELETE FROM transactions");
            stmt.executeUpdate("DELETE FROM accounts");
            stmt.executeUpdate("DELETE FROM customers");
            connection.commit();
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ignored) {
            }
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    /**
     * Closes the database connection and shuts down HSQLDB.
     */
    public void close() {
        if (connection != null) {
            try {
                try (Statement stmt = connection.createStatement()) {
                    stmt.executeUpdate("SHUTDOWN");
                }
                connection.close();
            } catch (SQLException ignored) {
            }
            connection = null;
        }
    }

    /**
     * Validates that the database has the expected table structure.
     * @throws SQLException if the structure is invalid
     */
    public void validateStructure() throws SQLException {
        String[] requiredTables = {"customers", "accounts", "transactions"};
        try (ResultSet tables = connection.getMetaData().getTables(null, null, "%", new String[]{"TABLE"})) {
            List<String> foundTables = new ArrayList<>();
            while (tables.next()) {
                foundTables.add(tables.getString("TABLE_NAME").toLowerCase());
            }
            for (String table : requiredTables) {
                if (!foundTables.contains(table)) {
                    throw new SQLException("Databasen saknar tabellen: " + table);
                }
            }
        }
    }

    // ---- Private helpers ----

    private void saveMetadata(int nextAccountId) throws SQLException {
        // Delete existing then insert (works with all HSQLDB versions)
        try (PreparedStatement psDel = connection.prepareStatement("DELETE FROM metadata WHERE key = 'nextAccountId'")) {
            psDel.executeUpdate();
        }
        try (PreparedStatement psIns = connection.prepareStatement("INSERT INTO metadata (key, value) VALUES ('nextAccountId', ?)")) {
            psIns.setString(1, String.valueOf(nextAccountId));
            psIns.executeUpdate();
        }
    }

    private int loadMetadata() throws SQLException {
        String sql = "SELECT value FROM metadata WHERE key = 'nextAccountId'";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return Integer.parseInt(rs.getString("value"));
            }
        }
        return 1001;
    }
}