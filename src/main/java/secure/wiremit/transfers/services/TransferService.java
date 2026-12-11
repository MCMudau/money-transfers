package secure.wiremit.transfers.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import secure.wiremit.transfers.dto.CreateTransferRequest;
import secure.wiremit.transfers.dto.CustomerResponse;
import secure.wiremit.transfers.dto.RecipientResponse;
import secure.wiremit.transfers.dto.TransferResponse;
import secure.wiremit.transfers.exceptions.BadRequestException;
import secure.wiremit.transfers.exceptions.ConflictException;
import secure.wiremit.transfers.exceptions.NotFoundException;
import secure.wiremit.transfers.models.Customer;
import secure.wiremit.transfers.models.Recipient;
import secure.wiremit.transfers.models.Transfer;
import secure.wiremit.transfers.models.TransferStatus;
import secure.wiremit.transfers.repos.CustomerRepository;
import secure.wiremit.transfers.repos.RecipientRepository;
import secure.wiremit.transfers.repos.TransferRepository;

/**
 * Business logic for transfers. The controller only handles HTTP;
 * every rule about transfers lives here.
 */
@Service
public class TransferService {

    // 3% fee, with a minimum of USD 2.00.
    static final BigDecimal FEE_RATE = new BigDecimal("0.03");
    static final BigDecimal MINIMUM_FEE = new BigDecimal("2.00");

    // Allowed transfer amounts, inclusive.
    static final BigDecimal MINIMUM_AMOUNT = new BigDecimal("10.00");
    static final BigDecimal MAXIMUM_AMOUNT = new BigDecimal("1000.00");

    private final CustomerRepository customerRepository;
    private final RecipientRepository recipientRepository;
    private final TransferRepository transferRepository;

    // Spring passes the repositories in (constructor injection).
    public TransferService(CustomerRepository customerRepository,
                           RecipientRepository recipientRepository,
                           TransferRepository transferRepository) {
        this.customerRepository = customerRepository;
        this.recipientRepository = recipientRepository;
        this.transferRepository = transferRepository;
    }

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

    /**
     * POST /transfers: validates the request, calculates the fee and
     * total, and saves the transfer as PENDING.
     */
    @Transactional
    public TransferResponse createTransfer(CreateTransferRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required");
        }
        if (request.customerId() == null) {
            throw new BadRequestException("customerId is required");
        }
        if (request.recipientId() == null) {
            throw new BadRequestException("recipientId is required");
        }

        BigDecimal amount = validateAmount(request.amount());

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new BadRequestException(
                        "Customer " + request.customerId() + " does not exist"));

        Recipient recipient = recipientRepository
                .findByIdAndCustomerId(request.recipientId(), customer.getId())
                .orElseThrow(() -> new BadRequestException(
                        "Recipient " + request.recipientId()
                                + " does not belong to customer " + customer.getId()));

        BigDecimal fee = calculateFee(amount);
        BigDecimal total = amount.add(fee);

        // Status (PENDING) and createdAt are set by Transfer.onCreate().
        Transfer saved = transferRepository.save(new Transfer(customer, recipient, amount, fee, total));
        return TransferResponse.from(saved);
    }

    /** GET /transfers/{id} */
    @Transactional(readOnly = true)
    public TransferResponse getTransfer(Long id) {
        return TransferResponse.from(findTransfer(id));
    }

    /**
     * PATCH /transfers/{id}/cancel: only a PENDING transfer can be cancelled.
     */
    @Transactional
    public TransferResponse cancelTransfer(Long id) {
        Transfer transfer = findTransfer(id);

        if (transfer.getStatus() != TransferStatus.PENDING) {
            throw new ConflictException("Transfer " + id + " is " + transfer.getStatus()
                    + " and cannot be cancelled. Only PENDING transfers can be cancelled.");
        }

        // Inside a transaction, Hibernate saves this change automatically
        // when the method returns.
        transfer.setStatus(TransferStatus.CANCELLED);
        return TransferResponse.from(transfer);
    }

    /** GET /transfers: every transfer, newest first. */
    @Transactional(readOnly = true)
    public List<TransferResponse> getAllTransfers() {
        return transferRepository.findAllByOrderByCreatedAtDescIdDesc().stream()
                .map(TransferResponse::from)
                .toList();
    }

    /**
     * GET /customers/{id}/transfers: newest first, optionally only one status.
     */
    @Transactional(readOnly = true)
    public List<TransferResponse> getCustomerTransfers(Long customerId, TransferStatus status) {
        if (!customerRepository.existsById(customerId)) {
            throw new NotFoundException("Customer " + customerId + " not found");
        }

        List<Transfer> transfers = (status == null)
                ? transferRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                : transferRepository.findByCustomerIdAndStatusOrderByCreatedAtDesc(customerId, status);

        return transfers.stream().map(TransferResponse::from).toList();
    }

    /** GET /customers: every customer, ordered by id. */
    @Transactional(readOnly = true)
    public List<CustomerResponse> getCustomers() {
        return customerRepository.findAll(Sort.by("id")).stream()
                .map(CustomerResponse::from)
                .toList();
    }

    /** GET /customers/{id}/recipients: the recipients a customer has saved. */
    @Transactional(readOnly = true)
    public List<RecipientResponse> getCustomerRecipients(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new NotFoundException("Customer " + customerId + " not found");
        }
        return recipientRepository.findByCustomerIdOrderByIdAsc(customerId).stream()
                .map(RecipientResponse::from)
                .toList();
    }

    private Transfer findTransfer(Long id) {
        return transferRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Transfer " + id + " not found"));
    }

    /**
     * Checks the amount is present, has at most 2 decimal places, and is
     * between 10 and 1,000 inclusive. Returns it with exactly 2 decimals.
     */
    private BigDecimal validateAmount(BigDecimal amount) {
        if (amount == null) {
            throw new BadRequestException("amount is required");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new BadRequestException("amount can have at most 2 decimal places");
        }
        if (amount.compareTo(MINIMUM_AMOUNT) < 0 || amount.compareTo(MAXIMUM_AMOUNT) > 0) {
            throw new BadRequestException("amount must be between 10.00 and 1000.00 USD");
        }
        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }
}
