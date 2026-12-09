package secure.wiremit.transfers.dto;

import secure.wiremit.transfers.models.Recipient;

/** What the API returns for a recipient. */
public record RecipientResponse(Long id, Long customerId, String fullName) {

    public static RecipientResponse from(Recipient recipient) {
        return new RecipientResponse(
                recipient.getId(),
                recipient.getCustomer().getId(),
                recipient.getFullName());
    }
}
