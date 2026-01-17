package de.hnu.data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/*
* ==================================================================================
 * ENTITY: PAYMENT
 * ==================================================================================
 * Handles financial settlement for the Rental Contract.
 *
 * +------------------------------------------------------+
 * |                      Payment                         |
 * +------------------------------------------------------+
 * | - paymentId: Long                                    |
 * | - amount: BigDecimal                                 |
 * | - paymentDateTime: LocalDateTime                     |
 * | - method: PaymentMethod {CREDIT_CARD, PAYPAL}        |
 * | - status: PaymentStatus {COMPLETED, FAILED, REFUNDED}|
 * +------------------------------------------------------+
 * | + process(): boolean                                 |
 * | + refund(): boolean                                  |
 * +------------------------------------------------------+
 */
@Entity
public class Payment {
    @Id
    @GeneratedValue
    @Column(nullable = false, updatable = false, comment = "Primary key for Payment entity")
    private Long paymentId;
    @Column(nullable = false, updatable = false, precision = 10, scale = 2, comment = "Total amount for the payment")
    private BigDecimal amount;
    @Column(nullable = false, updatable = false, columnDefinition = " TIMESTAMP DEFAULT CURRENT_TIMESTAMP", comment = "Timestamp when the payment was made")
    private LocalDateTime timestamp = LocalDateTime.now();
    @Enumerated(EnumType.ORDINAL)
    @Column(nullable = false, updatable = false, columnDefinition = " VARCHAR(20)", comment = "Method used for the payment")
    private PaymentMethod method;
    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false, updatable = false, comment = "Type of the payment")
    private PaymentType type;
    @Enumerated(EnumType.ORDINAL)
    @Column(nullable = false, columnDefinition = " VARCHAR(20)", comment = "Current status of the payment")
    private PaymentStatus status;

    // Relationships
    @ManyToOne
    @JoinColumn(name = "contract_id", nullable = false)
    @JsonIgnoreProperties("payments")
    private RentalContract rentalContract;

    public Payment() {
        // Default constructor for JPA
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }

    public PaymentType getType() {
        return type;
    }

    public void setType(PaymentType type) {
        this.type = type;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public RentalContract getRentalContract() {
        return rentalContract;
    }

    public void setRentalContract(RentalContract rentalContract) {
        this.rentalContract = rentalContract;
    }

    public boolean process() {
        // Simulate payment processing logic
        if (this.status == PaymentStatus.COMPLETED) {
            return true; // Payment already completed
        }
        if (!thirdPartyPaymentApi(this.amount, this.method)) {
            this.status = PaymentStatus.FAILED;
            return false; // Payment failed
        }
        this.status = PaymentStatus.COMPLETED;
        return true;
    }

    public boolean refund() {
        // Simulate refund processing logic
        if (this.status != PaymentStatus.COMPLETED) {
            return false; // Only completed payments can be refunded
        }
        if (!thirdPartyPaymentApi(this.amount.negate(), this.method)) {
            return false; // Refund failed
        }
        this.status = PaymentStatus.REFUNDED;
        return true;
    }

    private Boolean thirdPartyPaymentApi(BigDecimal amount, PaymentMethod method) {
        // Mock third-party payment API
        return true; // Assume success for this simulation
    }
}
