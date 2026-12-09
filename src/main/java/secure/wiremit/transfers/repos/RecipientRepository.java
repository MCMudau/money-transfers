package secure.wiremit.transfers.repos;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import secure.wiremit.transfers.models.Recipient;

/**
 * Database access for recipients.
 */
public interface RecipientRepository extends JpaRepository<Recipient, Long> {

    /**
     * Finds a recipient only if it belongs to the given customer.
     * Spring Data builds the query from the method name:
     * SELECT ... FROM recipients WHERE id = ? AND customer_id = ?
     */
    Optional<Recipient> findByIdAndCustomerId(Long id, Long customerId);

    /** All recipients saved by one customer, in the order they were added. */
    List<Recipient> findByCustomerIdOrderByIdAsc(Long customerId);
}
