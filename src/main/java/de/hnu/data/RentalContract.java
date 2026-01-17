package de.hnu.data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/* Represents a rental contract in the system. 
* +------------------------------------------------------+
 * |                  RentalContract                      |
 * +------------------------------------------------------+
 * | - contractId: Long                                   |
 * | - createdDateTime: LocalDateTime                     |
 * | - totalAmount: BigDecimal                            |
 * | - startDate: LocalDateTime                           |
 * | - endDate: LocalDateTime                             |
 * | - actualReturnDate: LocalDateTime                    |
 * | - insuranceEnabled: boolean                          |
 * | - isTerminated: boolean                              |
 * |                                                      |
 * | -- RELATIONSHIPS --                                  |
 * | - driver: Driver                                     |
 * | - car: Car                                           |
 * | - payment: Payment                                   |
 * |                                                      |
 * | -- SHARING LOGIC --                                  |
 * | - isSharingAgreed: boolean                           |
 * +------------------------------------------------------+
 * | + calculateTotal(): BigDecimal                       |
 * | + validateInsurance(): boolean                       |
 * | + enableSharing(): void                              |
 * | + disableSharing(): void                             |
 * | + extendRental(days): void                           |
 * | + terminate(): void                                  |         
 * +------------------------------------------------------+
*/
@Entity
@Table(name = "RENTAL_CONTRACT")
public class RentalContract {
    @Id
    @GeneratedValue
    private Long contractId;
    @Column(nullable = false, updatable = false, columnDefinition = " TIMESTAMP DEFAULT CURRENT_TIMESTAMP", comment = "Timestamp when the contract was created")
    private LocalDateTime createdDateTime = LocalDateTime.now();
    @Column(nullable = false, updatable = false, comment = "Start date of the rental period")
    private LocalDateTime startDate;
    @Column(nullable = false, comment = "End date of the rental period")
    private LocalDateTime endDate;
    @Column(comment = "Actual return date of the vehicle")
    private LocalDateTime actualReturnDate;
    @Column(nullable = false, precision = 10, scale = 2, comment = "Total amount for the rental contract")
    private BigDecimal totalAmount;
    @Column(nullable = false, columnDefinition = " BOOLEAN DEFAULT FALSE", comment = "Indicates if the contract is terminated")
    private boolean isTerminated;
    @Column(nullable = false, columnDefinition = " BOOLEAN DEFAULT FALSE", comment = "Indicates if sharing is agreed upon")
    private boolean isSharingAgreed;
    @Column(nullable = false, columnDefinition = " BOOLEAN DEFAULT FALSE", comment = "Indicates if insurance is enabled")
    private boolean insuranceEnabled = false;
    
    // Relationships
    @ManyToOne(cascade=CascadeType.PERSIST)
    @JoinColumn(name = "driver_id", nullable = false)
    @JsonIgnoreProperties("rentalContracts")
    private Driver driver;
    @ManyToOne(cascade=CascadeType.PERSIST)
    @JoinColumn(name = "car_id", nullable = false)
    @JsonIgnoreProperties("rentalContracts")
    private Car assignedCar;
    @OneToMany(mappedBy = "rentalContract", cascade = CascadeType.ALL)
    private List<Payment> payments = new ArrayList<>();

    public RentalContract() {
        // Default JAVA Constructor
    }

    // Business Logic Methods

    public BigDecimal getTotalPaid() {
        return payments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getBalance() {
        return totalAmount.subtract(getTotalPaid());
    }

    // Getters and Setters

    public void addPayment(Payment payment) {
        payments.add(payment);
        payment.setRentalContract(this);
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public LocalDateTime getCreatedDateTime() {
        return createdDateTime;
    }

    public void setCreatedDateTime(LocalDateTime createdDateTime) {
        this.createdDateTime = createdDateTime;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public LocalDateTime getActualReturnDate() {
        return actualReturnDate;
    }

    public void setActualReturnDate(LocalDateTime actualReturnDate) {
        this.actualReturnDate = actualReturnDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public boolean isTerminated() {
        return isTerminated;
    }

    public void setTerminated(boolean isTerminated) {
        this.isTerminated = isTerminated;
    }

    public boolean isSharingAgreed() {
        return isSharingAgreed;
    }

    public void setSharingAgreed(boolean isSharingAgreed) {
        this.isSharingAgreed = isSharingAgreed;
    }

    public boolean isInsuranceEnabled() {
        return insuranceEnabled;
    }

    public void setInsuranceEnabled(boolean insuranceEnabled) {
        this.insuranceEnabled = insuranceEnabled;
    }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }

    public Car getAssignedCar() {
        return assignedCar;
    }

    public void setAssignedCar(Car assignedCar) {
        this.assignedCar = assignedCar;
    }

    public List<Payment> getPayments() {
        return payments;
    }

    public void setPayments(List<Payment> payments) {
        this.payments = payments;
    }


}
