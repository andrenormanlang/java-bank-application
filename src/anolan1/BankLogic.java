package anolan1;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;

/**
 * @author Andre Lang
 * @username anolan-1
 *
 * BankLogic is the facade used by the test program.
 */
public class BankLogic implements Serializable {
	private static final long serialVersionUID = 1L;
	private final List<Customer> customers;
	private int nextAccountId;

	public BankLogic() {
		this.customers = new ArrayList<>();
		this.nextAccountId = 1001;
	}

	public List<String> getAllCustomers() {
		List<String> result = new ArrayList<>();
		for (Customer customer : customers) {
			result.add(customer.getCustomerInfo());
		}
		return result;
	}

	public boolean createCustomer(String name, String surname, String pNo) {
		if (findCustomer(pNo) != null) {
			return false;
		}
		customers.add(new Customer(name, surname, pNo));
		return true;
	}

	public boolean changeCustomerName(String name, String surname, String pNo) {
		Customer customer = findCustomer(pNo);
		if (customer == null) {
			return false;
		}
		if ((name == null || name.isEmpty()) && (surname == null || surname.isEmpty())) {
			return false;
		}
		return customer.updateName(name, surname);
	}

	public List<String> getCustomer(String pNo) {
		Customer customer = findCustomer(pNo);
		if (customer == null) {
			return null;
		}
		List<String> result = new ArrayList<>();
		result.add(customer.getCustomerInfo());
		for (Account account : customer.getAccounts()) {
			result.add(account.getAccountInfo());
		}
		return result;
	}

	public int createSavingsAccount(String pNo) {
		Customer customer = findCustomer(pNo);
		if (customer == null) {
			return -1;
		}
		int accountId = nextAccountId++;
		customer.addAccount(new SavingsAccount(accountId));
		return accountId;
	}

	public int createCreditAccount(String pNo) {
		Customer customer = findCustomer(pNo);
		if (customer == null) {
			return -1;
		}
		int accountId = nextAccountId++;
		customer.addAccount(new CreditAccount(accountId));
		return accountId;
	}

	public String getAccount(String pNo, int accountId) {
		Customer customer = findCustomer(pNo);
		if (customer == null) {
			return null;
		}
		Account account = customer.findAccount(accountId);
		if (account == null) {
			return null;
		}
		return account.getAccountInfo();
	}

	public boolean deposit(String pNo, int accountId, int amount) {
		Customer customer = findCustomer(pNo);
		if (customer == null) {
			return false;
		}
		Account account = customer.findAccount(accountId);
		if (account == null) {
			return false;
		}
		return account.deposit(amount);
	}

	public boolean withdraw(String pNo, int accountId, int amount) {
		Customer customer = findCustomer(pNo);
		if (customer == null) {
			return false;
		}
		Account account = customer.findAccount(accountId);
		if (account == null) {
			return false;
		}
		return account.withdraw(amount);
	}

	public String closeAccount(String pNo, int accountId) {
		Customer customer = findCustomer(pNo);
		if (customer == null) {
			return null;
		}
		Account account = customer.removeAccount(accountId);
		if (account == null) {
			return null;
		}
		return account.getClosureInfo();
	}

	public List<String> deleteCustomer(String pNo) {
		Customer customer = findCustomer(pNo);
		if (customer == null) {
			return null;
		}
		customers.remove(customer);

		List<String> result = new ArrayList<>();
		result.add(customer.getCustomerInfo());
		for (Account account : customer.getAccounts()) {
			result.add(account.getClosureInfo());
		}
		return result;
	}

	public List<String> getTransactions(String pNo, int accountId) {
		Customer customer = findCustomer(pNo);
		if (customer == null) {
			return null;
		}
		Account account = customer.findAccount(accountId);
		if (account == null) {
			return null;
		}
		return account.getTransactions();
	}

	public String getTransactionStatement(String pNo, int accountId) {
		Customer customer = findCustomer(pNo);
		if (customer == null) {
			return null;
		}
		Account account = customer.findAccount(accountId);
		if (account == null) {
			return null;
		}

		StringBuilder statement = new StringBuilder();
		statement.append("Kontoutdrag\n");
		statement.append("Datum: ").append(LocalDate.now()).append('\n');
		statement.append("Kund: ").append(customer.getCustomerInfo()).append('\n');
		statement.append("Konto: ").append(account.getAccountInfo()).append('\n');
		statement.append("Saldo: ").append(MoneyUtil.formatMoney(account.getBalance())).append(" kr\n\n");
		statement.append("Transaktioner:\n");

		List<String> transactions = account.getTransactions();
		if (transactions.isEmpty()) {
			statement.append("Inga transaktioner registrerade.\n");
		} else {
			for (String transaction : transactions) {
				statement.append(transaction).append('\n');
			}
		}
		return statement.toString();
	}

	public void saveToFile(Path file) throws IOException {
		Path parent = file.getParent();
		if (parent != null) {
			Files.createDirectories(parent);
		}
		try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(file))) {
			output.writeObject(this);
		}
	}

	public static BankLogic loadFromFile(Path file) throws IOException, ClassNotFoundException {
		try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(file))) {
			Object object = input.readObject();
			if (!(object instanceof BankLogic)) {
				throw new IOException("Filen innehåller inte bankdata.");
			}
			BankLogic loaded = (BankLogic) object;
			loaded.normalizeNextAccountId();
			return loaded;
		}
	}

	private void normalizeNextAccountId() {
		int highestAccountId = 1000;
		for (Customer customer : customers) {
			for (Account account : customer.getAccounts()) {
				highestAccountId = Math.max(highestAccountId, account.getAccountId());
			}
		}
		nextAccountId = Math.max(nextAccountId, highestAccountId + 1);
		if (nextAccountId < 1001) {
			nextAccountId = 1001;
		}
	}

	private Customer findCustomer(String pNo) {
		for (Customer customer : customers) {
			if (customer.getPersonalNumber().equals(pNo)) {
				return customer;
			}
		}
		return null;
	}

	// ---- JSON persistence (Gson) ----

	/**
	 * Saves the complete bank state to a JSON file using Gson.
	 */
	public void saveToJson(Path file) throws IOException {
		Path parent = file.getParent();
		if (parent != null) {
			Files.createDirectories(parent);
		}
		BankData data = exportBankData();
		String json = new GsonBuilder()
			.setPrettyPrinting()
			.registerTypeAdapter(LocalDateTime.class, (JsonSerializer<LocalDateTime>) (src, type, context) ->
				new JsonPrimitive(src.toString()))
			.registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>) (jsonEl, type, context) ->
				LocalDateTime.parse(jsonEl.getAsString()))
			.create()
			.toJson(data);
		Files.writeString(file, json, StandardCharsets.UTF_8);
	}

	/**
	 * Loads bank state from a JSON file using Gson.
	 */
	public static BankLogic loadFromJson(Path file) throws IOException {
		String json = Files.readString(file, StandardCharsets.UTF_8);
		Gson gson = new GsonBuilder()
			.registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>) (jsonEl, type, context) ->
				LocalDateTime.parse(jsonEl.getAsString()))
			.create();
		BankData data = gson.fromJson(json, BankData.class);
		if (data == null) {
			throw new IOException("JSON-filen är tom eller ogiltig.");
		}
		return importBankData(data);
	}

	/**
	 * Exports all accounts to a CSV file with headers:
	 * Personal Number;Name;Surname;Account ID;Account Type;Balance;Free Withdrawal Used
	 */
	public void exportAllAccountsToCsv(Path file) throws IOException {
		Path parent = file.getParent();
		if (parent != null) {
			Files.createDirectories(parent);
		}
		StringBuilder sb = new StringBuilder();
		sb.append("Personal Number;Name;Surname;Account ID;Account Type;Balance;Free Withdrawal Used\n");
		for (Customer customer : customers) {
			for (Account account : customer.getAccounts()) {
				sb.append(customer.getPersonalNumber()).append(";");
				sb.append(customer.getName()).append(";");
				sb.append(customer.getSurname()).append(";");
				sb.append(account.getAccountId()).append(";");
				String type = (account instanceof CreditAccount) ? "CreditAccount" : "SavingsAccount";
				sb.append(type).append(";");
				sb.append(account.getBalance()).append(";");
				if (account instanceof SavingsAccount) {
					sb.append(((SavingsAccount) account).isFreeWithdrawalUsed());
				} else {
					sb.append("false");
				}
				sb.append("\n");
			}
		}
		Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
	}

	// ---- Helpers for JSON data conversion ----

	private BankData exportBankData() {
		BankData data = new BankData();
		data.setNextAccountId(nextAccountId);
		for (Customer customer : customers) {
			BankData.CustomerData cd = new BankData.CustomerData();
			cd.setPersonalNumber(customer.getPersonalNumber());
			cd.setName(customer.getName());
			cd.setSurname(customer.getSurname());
			for (Account account : customer.getAccounts()) {
				BankData.AccountData ad = new BankData.AccountData();
				ad.setAccountId(account.getAccountId());
				ad.setAccountType(account instanceof CreditAccount ? "CreditAccount" : "SavingsAccount");
				ad.setBalance(account.getBalance());
				if (account instanceof SavingsAccount) {
					ad.setFreeWithdrawalUsed(((SavingsAccount) account).isFreeWithdrawalUsed());
				}
				for (Transaction t : account.getRawTransactions()) {
					BankData.TransactionData td = new BankData.TransactionData();
					td.setTimestamp(t.getTimestamp());
					td.setAmount(t.getAmount());
					td.setBalanceAfter(t.getBalanceAfter());
					ad.getTransactions().add(td);
				}
				cd.getAccounts().add(ad);
			}
			data.getCustomers().add(cd);
		}
		return data;
	}

	private static BankLogic importBankData(BankData data) {
		BankLogic bl = new BankLogic();
		bl.customers.clear();
		for (BankData.CustomerData cd : data.getCustomers()) {
			Customer customer = new Customer(cd.getName(), cd.getSurname(), cd.getPersonalNumber());
			for (BankData.AccountData ad : cd.getAccounts()) {
				Account account;
				if ("CreditAccount".equals(ad.getAccountType())) {
					account = new CreditAccount(ad.getAccountId());
					((CreditAccount) account).restoreState(ad.getBalance());
				} else {
					SavingsAccount sa = new SavingsAccount(ad.getAccountId());
					sa.restoreState(ad.getBalance(), ad.isFreeWithdrawalUsed());
					account = sa;
				}
				// Restore transactions
				if (ad.getTransactions() != null) {
					List<Transaction> transList = new ArrayList<>();
					for (BankData.TransactionData td : ad.getTransactions()) {
						transList.add(new Transaction(td.getTimestamp(), td.getAmount(), td.getBalanceAfter()));
					}
					account.restoreTransactions(transList);
				}
				customer.addAccount(account);
			}
			bl.customers.add(customer);
		}
		bl.nextAccountId = Math.max(data.getNextAccountId(), 1001);
		return bl;
	}

	// ---- Database persistence (HSQLDB) ----

	/**
	 * Saves the complete bank state to the HSQLDB database.
	 */
	public void saveToDatabase() throws SQLException {
		DatabaseManager db = new DatabaseManager();
		try {
			db.saveBankData(customers, nextAccountId);
		} finally {
			db.close();
		}
	}

	/**
	 * Loads the complete bank state from the HSQLDB database.
	 * If the bank already has customers, they are cleared first.
	 */
	public void loadFromDatabase() throws SQLException, ClassNotFoundException {
		DatabaseManager db = new DatabaseManager();
		try {
			if (!db.hasData()) {
				throw new SQLException("Databasen innehåller ingen bankdata.");
			}
			Map<String, Object> data = db.loadBankData();
			@SuppressWarnings("unchecked")
			List<Customer> loadedCustomers = (List<Customer>) data.get("customers");
			int loadedNextAccountId = (int) data.get("nextAccountId");

			// Clear current data and load new data
			customers.clear();
			customers.addAll(loadedCustomers);
			nextAccountId = Math.max(loadedNextAccountId, 1001);
		} finally {
			db.close();
		}
	}
}
