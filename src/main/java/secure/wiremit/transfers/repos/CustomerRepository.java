package secure.wiremit.transfers.repos;

import org.springframework.data.jpa.repository.JpaRepository;

import secure.wiremit.transfers.models.Customer;

/**
 * Database access for customers. JpaRepository already gives us
 * findById, existsById, save, etc., so nothing extra is needed.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
