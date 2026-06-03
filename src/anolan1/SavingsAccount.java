package anolan1;

import java.math.BigDecimal;

/**
 * @author Andre Lang
 * @username anolan-1
 *
 * Savings account:
 * - One free withdrawal per year
 * - After the first withdrawal, 2% withdrawal fee is added
 * - Interest on close: 2.4%
 */
public class SavingsAccount extends Account {
	private static final BigDecimal WITHDRAW_FEE_RATE = new BigDecimal("0.02");
	private static final BigDecimal CLOSE_INTEREST_RATE = new BigDecimal("0.024");

	private boolean freeWithdrawalUsed;

	public SavingsAccount(int accountId) {
		super(accountId);
		this.freeWithdrawalUsed = false;
	}

	@Override
	protected boolean withdrawMoney(BigDecimal amount) {
		BigDecimal fee = MoneyUtil.toMoney(0);
		if (freeWithdrawalUsed) {
			fee = MoneyUtil.percent(amount, WITHDRAW_FEE_RATE);
		}
		BigDecimal totalToWithdraw = MoneyUtil.toMoney(amount.add(fee));
		if (getBalance().compareTo(totalToWithdraw) < 0) {
			return false;
		}

		applyTransaction(totalToWithdraw.negate());
		freeWithdrawalUsed = true;
		return true;
	}

	@Override
	protected BigDecimal calculateInterestOnClose() {
		return MoneyUtil.percent(getBalance(), CLOSE_INTEREST_RATE);
	}

	@Override
	protected String getAccountTypeName() {
		return "Sparkonto";
	}

	@Override
	protected String getInterestRatePresentation() {
		return "2,4 %";
	}

	// ---- Package-private helper for database restore ----

	/**
	 * Restores the full internal state of this account from the database.
	 */
	void restoreState(BigDecimal balance, boolean freeWithdrawalUsed) {
		restoreBalance(balance);
		this.freeWithdrawalUsed = freeWithdrawalUsed;
	}

	boolean isFreeWithdrawalUsed() {
		return freeWithdrawalUsed;
	}
}
