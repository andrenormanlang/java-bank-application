package anolan1;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author Andre Lang
 * @username anolan-1
 *
 * Abstract base class for different account types.
 */
public abstract class Account implements Serializable {
	private static final long serialVersionUID = 1L;
	private final int accountId;
	private BigDecimal balance;
	private final List<Transaction> transactions;

	protected Account(int accountId) {
		this.accountId = accountId;
		this.balance = MoneyUtil.toMoney(0);
		this.transactions = new ArrayList<>();
	}

	public int getAccountId() {
		return accountId;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public boolean deposit(int amount) {
		if (amount <= 0) {
			return false;
		}
		BigDecimal money = MoneyUtil.toMoney(amount);
		applyTransaction(money);
		return true;
	}

	public boolean withdraw(int amount) {
		if (amount <= 0) {
			return false;
		}
		return withdrawMoney(MoneyUtil.toMoney(amount));
	}

	protected void applyTransaction(BigDecimal delta) {
		LocalDateTime now = LocalDateTime.now();
		balance = MoneyUtil.toMoney(balance.add(delta));
		transactions.add(new Transaction(now, delta, balance));
	}

	public List<String> getTransactions() {
		if (transactions.isEmpty()) {
			return Collections.emptyList();
		}
		List<String> result = new ArrayList<>();
		for (Transaction transaction : transactions) {
			result.add(transaction.toPresentationString());
		}
		return result;
	}

	public String getAccountInfo() {
		return accountId + " " + MoneyUtil.formatMoney(balance) + " kr " + getAccountTypeName() + " " + getInterestRatePresentation();
	}

	public String getClosureInfo() {
		BigDecimal interest = calculateInterestOnClose();
		return accountId + " " + MoneyUtil.formatMoney(balance) + " kr " + getAccountTypeName() + " " + MoneyUtil.formatMoney(interest) + " kr";
	}

	/**
	 * Performs a withdrawal following the rules for the specific account type.
	 * Must apply the full delta (negative) via applyTransaction on success.
	 */
	protected abstract boolean withdrawMoney(BigDecimal amount);

	/**
	 * Calculates interest (or debt interest) when the account is closed.
	 */
	protected abstract BigDecimal calculateInterestOnClose();

	protected abstract String getAccountTypeName();

	/**
	 * Returns the interest rate presentation for getAccountInfo(), e.g. "2,4 %".
	 */
	protected abstract String getInterestRatePresentation();

	// ---- Package-private helpers for database restore ----

	/**
	 * Returns the raw transaction list (not strings) for DB persistence.
	 */
	List<Transaction> getRawTransactions() {
		return transactions;
	}

	/**
	 * Sets balance directly (used when loading from database).
	 */
	void restoreBalance(BigDecimal balance) {
		this.balance = MoneyUtil.toMoney(balance);
	}

	/**
	 * Replaces the transaction list (used when loading from database).
	 */
	void restoreTransactions(List<Transaction> transactionList) {
		this.transactions.clear();
		this.transactions.addAll(transactionList);
	}
}