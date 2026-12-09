package secure.wiremit.transfers.dto;

import secure.wiremit.transfers.models.Customer;

/** What the API returns for a customer. */
public record CustomerResponse(Long id, String fullName, String email) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getFullName(), customer.getEmail());
    }
}
