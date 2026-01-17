package de.hnu.data;

import java.math.BigDecimal;
import java.util.Date;

/* Represents a rental contract in the system. 
+------------------------------------------------------+
|                    RentalContract                    |
+------------------------------------------------------+
| - contractId: Long                                   |
| - startDate: Date                                    |
| - endDate: DateTime                                  |
| - assignedCar: Car                                   |
| - isSharingAgreed: boolean                           |
| - isNavigationIncluded: boolean                      |
| - totalCost: BigDecimal                              |
| - payment: Payment                                   |
| - isActive: boolean                                  |
+------------------------------------------------------+
| + validateInsurance(): boolean                       |
| + extendContract(days: int): void                    |
| + terminate(): void                                  |
+------------------------------------------------------+
*/
public class RentalContract {
    private Long contractId;
    private Date startDate;
    private Date endDate;
    private Car assignedCar;
    private boolean isSharingAgreed;
    private BigDecimal totalCost;
    private Payment payment;
    private boolean isActive;

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public Car getAssignedCar() {
        return assignedCar;
    }

    public void setAssignedCar(Car assignedCar) {
        this.assignedCar = assignedCar;
    }

    public boolean isSharingAgreed() {
        return isSharingAgreed;
    }

    public void setSharingAgreed(boolean isSharingAgreed) {
        this.isSharingAgreed = isSharingAgreed;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    @Override
    public String toString() {
        return "RentalContract [contractId=" + contractId + ", startDate=" + startDate + ", endDate=" + endDate
                + ", assignedCar=" + assignedCar + ", isSharingAgreed=" + isSharingAgreed + ", totalCost=" + totalCost
                + ", payment=" + payment + ", isActive=" + isActive + "]";
    }

    public boolean validateInsurance() {
        // Implementation here
        return false;
    }

    public void extendContract(int days) {
        // Implementation here
    }

    public void terminate() {
        // Implementation here
    }
}
