package anolan1;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author Andre Lang
 * @username anolan-1
 *
 * Represents a bank customer.
 */
public class Customer implements Serializable {
	private static final long serialVersionUID = 1L;
	private final String personalNumber;
	private String name;
	private String surname;
	private final List<Account> accounts;

	public Customer(String name, String surname, String personalNumber) {
		this.name = name;
		this.surname = surname;
		this.personalNumber = personalNumber;
		this.accounts = new ArrayList<>();
	}

	public String getPersonalNumber() {
		return personalNumber;
	}

	public String getName() {
		return name;
	}

	public String getSurname() {
		return surname;
	}

	public boolean updateName(String newName, String newSurname) {
		boolean changed = false;
		if (newName != null && !newName.isEmpty()) {
			name = newName;
			changed = true;
		}
		if (newSurname != null && !newSurname.isEmpty()) {
			surname = newSurname;
			changed = true;
		}
		return changed;
	}

	public String getCustomerInfo() {
		return personalNumber + " " + name + " " + surname;
	}

	public List<Account> getAccounts() {
		return Collections.unmodifiableList(accounts);
	}

	public void addAccount(Account account) {
		accounts.add(account);
	}

	public Account findAccount(int accountId) {
		for (Account account : accounts) {
			if (account.getAccountId() == accountId) {
				return account;
			}
		}
		return null;
	}

	public Account removeAccount(int accountId) {
		for (int i = 0; i < accounts.size(); i++) {
			if (accounts.get(i).getAccountId() == accountId) {
				return accounts.remove(i);
			}
		}
		return null;
	}
}
