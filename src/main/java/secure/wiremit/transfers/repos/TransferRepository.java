package secure.wiremit.transfers.repos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import secure.wiremit.transfers.models.Transfer;
import secure.wiremit.transfers.models.TransferStatus;

/**
 * Database access for transfers.
 */
public interface TransferRepository extends JpaRepository<Transfer, Long> {

    /** Every transfer, newest first. */
    List<Transfer> findAllByOrderByCreatedAtDescIdDesc();

    /** A customer's transfers, newest first. */
    List<Transfer> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    /** A customer's transfers with one status, newest first. */
    List<Transfer> findByCustomerIdAndStatusOrderByCreatedAtDesc(Long customerId, TransferStatus status);
}
