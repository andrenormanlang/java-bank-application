package anolan1;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @author Andre Lang
 * @username anolan-1
 *
 * Represents one transaction on an account.
 */
public class Transaction implements Serializable {
	private static final long serialVersionUID = 1L;
	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	private final LocalDateTime timestamp;
	private final BigDecimal amount;
	private final BigDecimal balanceAfter;

	public Transaction(LocalDateTime timestamp, BigDecimal amount, BigDecimal balanceAfter) {
		this.timestamp = timestamp;
		this.amount = MoneyUtil.toMoney(amount);
		this.balanceAfter = MoneyUtil.toMoney(balanceAfter);
	}

	public String toPresentationString() {
		String dateTime = timestamp.format(FORMATTER);
		return dateTime + " " + MoneyUtil.formatMoney(amount) + " kr Saldo: " + MoneyUtil.formatMoney(balanceAfter) + " kr";
	}

	// ---- Package-private getters for database persistence ----

	LocalDateTime getTimestamp() {
		return timestamp;
	}

	BigDecimal getAmount() {
		return amount;
	}

	BigDecimal getBalanceAfter() {
		return balanceAfter;
	}
}
