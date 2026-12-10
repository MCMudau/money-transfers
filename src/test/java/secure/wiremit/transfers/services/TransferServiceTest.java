package secure.wiremit.transfers.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import secure.wiremit.transfers.repos.CustomerRepository;
import secure.wiremit.transfers.repos.RecipientRepository;
import secure.wiremit.transfers.repos.TransferRepository;

/**
 * Unit tests for TransferService.calculateFee.
 * Plain JUnit: no Spring context or database is needed.
 */
class TransferServiceTest {

    // calculateFee does not touch the database, so the repositories
    // can be empty mocks.
    private final TransferService service = new TransferService(
            mock(CustomerRepository.class),
            mock(RecipientRepository.class),
            mock(TransferRepository.class));

    // The expected results from the brief.
    @ParameterizedTest(name = "fee for {0} is {1}")
    @CsvSource({
            "10.00,   2.00",   // 3% = 0.30, below the minimum
            "50.00,   2.00",   // 3% = 1.50, below the minimum
            "66.67,   2.00",   // 3% = 2.0001, rounds to 2.00
            "100.00,  3.00",   // 3% = 3.00, above the minimum
            "1000.00, 30.00"   // 3% = 30.00, the largest allowed amount
    })
    void calculatesFeeForBriefExamples(String amount, String expectedFee) {
        BigDecimal fee = service.calculateFee(new BigDecimal(amount));

        // assertEquals on BigDecimal also checks the scale,
        // so this proves the fee is returned with exactly 2 decimals.
        assertEquals(new BigDecimal(expectedFee), fee);
    }

    // Extra cases around the minimum and rounding.
    @ParameterizedTest(name = "fee for {0} is {1}")
    @CsvSource({
        
            "66.66,  2.00",   // 3% = 1.9998, rounds to 2.00
            "66.84,  2.01",   // 3% = 2.0052, first amount just above the minimum
            "123.45, 3.70",   // 3% = 3.7035, rounds down
            "123.50, 3.71"    // 3% = 3.705, rounds half up
    })
    void roundsToCentsAndAppliesMinimum(String amount, String expectedFee) {
        assertEquals(new BigDecimal(expectedFee), service.calculateFee(new BigDecimal(amount)));
    }

    @Test
    void rejectsMissingAmount() {
        assertThrows(IllegalArgumentException.class, () -> service.calculateFee(null));
    }
}
