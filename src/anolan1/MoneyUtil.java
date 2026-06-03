package anolan1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * @author Andre Lang
 * @username anolan-1
 *
 * Utility methods for money and percentage formatting.
 */
public final class MoneyUtil {
	private static final Locale LOCALE = Locale.of("sv", "SE");

	private MoneyUtil() {
		// Utility class
	}

	public static BigDecimal toMoney(int amount) {
		return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
	}

	public static BigDecimal toMoney(BigDecimal amount) {
		return amount.setScale(2, RoundingMode.HALF_UP);
	}

	public static BigDecimal percent(BigDecimal base, BigDecimal rate) {
		return base.multiply(rate).setScale(2, RoundingMode.HALF_UP);
	}

	public static String formatMoney(BigDecimal amount) {
		DecimalFormatSymbols symbols = new DecimalFormatSymbols(LOCALE);
		DecimalFormat format = new DecimalFormat("#,##0.00", symbols);
		format.setGroupingUsed(true);
		format.setMinimumFractionDigits(2);
		format.setMaximumFractionDigits(2);
		return format.format(amount);
	}
}
