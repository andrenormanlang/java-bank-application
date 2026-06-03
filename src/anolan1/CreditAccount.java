package anolan1;

import java.math.BigDecimal;

/**
 * @author Andre Lang
 * @username anolan-1
 *
 * Credit account:
 * - Credit limit: -5000
 * - Positive balance rate: 1.1%
 * - Negative balance debt rate: 5%
 */
public class CreditAccount extends Account {
	private static final BigDecimal CREDIT_LIMIT = new BigDecimal("-5000.00");
	private static final BigDecimal POSITIVE_INTEREST_RATE = new BigDecimal("0.011");
	private static final BigDecimal NEGATIVE_DEBT_RATE = new BigDecimal("0.05");

	public CreditAccount(int accountId) {
		super(accountId);
	}

	@Override
	protected boolean withdrawMoney(BigDecimal amount) {
		BigDecimal newBalance = MoneyUtil.toMoney(getBalance().subtract(amount));
		if (newBalance.compareTo(CREDIT_LIMIT) < 0) {
			return false;
		}
		applyTransaction(amount.negate());
		return true;
	}

	@Override
	protected BigDecimal calculateInterestOnClose() {
		if (getBalance().compareTo(BigDecimal.ZERO) < 0) {
			return MoneyUtil.percent(getBalance(), NEGATIVE_DEBT_RATE);
		}
		return MoneyUtil.percent(getBalance(), POSITIVE_INTEREST_RATE);
	}

	@Override
	protected String getAccountTypeName() {
		return "Kreditkonto";
	}

	@Override
	protected String getInterestRatePresentation() {
		if (getBalance().compareTo(BigDecimal.ZERO) < 0) {
			return "5 %";
		}
		return "1,1 %";
	}

	// ---- Package-private helper for database restore ----

	/**
	 * Restores the balance from database (no additional fields needed for CreditAccount).
	 */
	void restoreState(BigDecimal balance) {
		restoreBalance(balance);
	}
}
