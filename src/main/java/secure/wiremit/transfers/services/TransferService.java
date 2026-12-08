package secure.wiremit.transfers.services;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;

/**
 * Business logic for transfers.
 */
@Service
public class TransferService {

    // 3% fee, with a minimum of USD 2.00.
    static final BigDecimal FEE_RATE = new BigDecimal("0.03");
    static final BigDecimal MINIMUM_FEE = new BigDecimal("2.00");

    /**
     * Calculates the fee for a transfer amount: 3% of the amount,
     * but never less than USD 2.00, rounded to cents.
     *
     * Fixes to the original Python version:
     *  - the rate was 0.3 (30%) instead of 0.03 (3%);
     *  - "fee == 2" compared instead of assigning, so the minimum never applied;
     *  - round(fee) rounded to whole dollars instead of cents;
     *  - it used floats, which cannot represent money exactly. BigDecimal can.
     */
    public BigDecimal calculateFee(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("amount is required");
        }

        BigDecimal fee = amount.multiply(FEE_RATE).setScale(2, RoundingMode.HALF_UP);

        // max() returns the larger of the two, so the fee is at least 2.00.
        return fee.max(MINIMUM_FEE);
    }
}
