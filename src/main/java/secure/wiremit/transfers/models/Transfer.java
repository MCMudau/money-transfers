package secure.wiremit.transfers.models;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * One money transfer from a customer to one of their recipients.
 * Maps to the transfers table.
 */
@Entity
@Table(
        name = "transfers",
        check = @CheckConstraint(name = "transfers_amount_check",
                                 constraint = "amount BETWEEN 10 AND 1000"))
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false)
    private Recipient recipient;

    // NUMERIC(12,2). BigDecimal keeps money exact; double would not.
    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "fee", nullable = false, precision = 12, scale = 2)
    private BigDecimal fee;

    @Column(name = "total", nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    // Stored as text ('PENDING', 'PAID', ...), not as a number,
    // so the column matches the CHECK constraint in schema.sql.
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private TransferStatus status;

    // TIMESTAMPTZ: a point in time with its time zone offset.
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected Transfer() {
    }

    public Transfer(Customer customer, Recipient recipient,
                    BigDecimal amount, BigDecimal fee, BigDecimal total) {
        this.customer = customer;
        this.recipient = recipient;
        this.amount = amount;
        this.fee = fee;
        this.total = total;
    }

    // Runs just before the row is first inserted. Mirrors the
    // DEFAULT 'PENDING' and DEFAULT now() in schema.sql.
    @PrePersist
    void onCreate() {
        if (status == null) {
            status = TransferStatus.PENDING;
        }
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Recipient getRecipient() {
        return recipient;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public TransferStatus getStatus() {
        return status;
    }

    public void setStatus(TransferStatus status) {
        this.status = status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
