package de.hnu;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import de.hnu.data.Car;
import de.hnu.data.CarStatus;
import de.hnu.data.Driver;
import de.hnu.data.Payment;
import de.hnu.data.PaymentMethod;
import de.hnu.data.PaymentStatus;
import de.hnu.data.PaymentType;
import de.hnu.data.RentalContract;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

/*
 * ===================================================================================
 * RENTAL SERVICE
 * ===================================================================================
 * 1. findAvailableCars(LocalDateTime start, LocalDateTime end, Long brandId)
 * - Query database for Cars that do NOT have a non-terminated RentalContract overlapping these dates.
 * - Supports optional 'brandId' filter.
 * - Returns List<Car>.
 *
 * 2. estimateRentalCost(Long carId, int days, int hours, boolean insurance)
 * - Retrieves the Car to get 'pricePerDay' and 'pricePerHour'.
 * - Calculates total cost including optional Insurance fees.
 * - Returns BigDecimal.
 *
 * 3. getDriverActiveRentals(Long driverId)
 * - Returns all RentalContracts where isTerminated is false AND endDate > current_date.
 * - Used for Driver dashboard.
 *
 * 4. createRentalContract(Long driverId, Long carId, DateTime start, DateTime end, boolean insurance)
 * - Creates a SINGLE new RentalContract linked to the Driver and Car.
 * - Calculates total amount based on duration and insurance choice.
 * - Creates the initial Payment record (Type: INITIAL).
 * - Calls entityManager.persist(contract).
 *
 * 5. toggleCarSharing(Long contractId)
 * - Toggles the 'isSharingAgreed' flag (True <-> False).
 * - Logs that the driver is willing (or not) to accept passengers.
 *
 * 6. toggleInsurance(Long contractId)
 * - Toggles 'insuranceEnabled' flag.
 * - Recalculates the total contract amount.
 * - If Added: Creates a new Payment (Type: INSURANCE).
 * - If Removed: Finds the existing Insurance payment and marks it as REFUNDED.
 *
 * 7. extendRental(Long contractId, int days)
 * - Updates the contract 'endDate'.
 * - Recalculates total amount based on new duration.
 * - Creates a new Payment for the difference (Type: EXTENSION).
 *
 * 8. completeCarRental(Long contractId)
 * - Sets 'actualReturnDate' to NOW and marks contract as terminated.
 * - Logic Check: If actualReturnDate > endDate, calculates Overdue Penalty.
 * - If Overdue: Creates a one-time Payment (Type: PENALTY).
 * - Sets Car status back to AVAILABLE.
 *
 * 9. terminate(Long contractId)
 * - Immediately cancels the contract.
 * - Refund Logic: Iterates through ALL active payments and updates status to REFUNDED.
 * - Frees the Car for other users.
 * ==================================================================================
 * From : RentalContract.java
 * ------------------------------------------------------
 * | + validateInsurance(): boolean  -> 6                 |
 * | + enableSharing(): void   -> 6                       |
 * | + disableSharing(): void  -> 6                       |
 * | + extendRental(days): void -> 7                      |
 * | + terminate(): void - > 9                            | 
 * ------------------------------------------------------
 * =================================================================================
 * RENTAL SERVICE (API)
 * ===================================================================================
 * * READ OPERATIONS:
 * 1. GET /rental/available - Find cars free during a specific time range.
 * 2. GET /rental/estimate  - Calculate price before booking.
 * 3. GET /rental/driver/{id} - Get active rentals for a driver.
 * * * WRITE OPERATIONS:
 * 4. POST /rental/create   - Sign a new contract.
 * 5. PUT /rental/{id}/share - Toggle car sharing (On/Off).
 * 6. PUT /rental/{id}/insurance - Toggle insurance (Recalculates cost).
 * 7. PUT /rental/{id}/extend - Add days to rental (Charges extra).
 * 8. PUT /rental/{id}/complete - Return car normally.
 * 9. PUT /rental/{id}/terminate - Cancel immediately (Refunds remaining).
 * ===================================================================================
 */

@Service
@Transactional
@RestController
public class RentalService {

    @PersistenceContext
    private EntityManager em;

    private static final BigDecimal INSURANCE_DAILY_RATE = new BigDecimal("15.00");
    private static final BigDecimal OVERDUE_PENALTY_RATE = new BigDecimal("50.00");

    /**
     * 1. Find Available Cars
     * URL: GET /rental/available?start=...&end=...&brandId=...
     * Format for Dates: YYYY-MM-DDTHH:MM:SS (e.g., 2026-05-20T10:00:00)
     */
    @GetMapping("/rental/available")
    public List<Car> findAvailableCars(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start, 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end, 
            @RequestParam(required = false) Long brandId) {

        StringBuilder queryStr = new StringBuilder(
            "SELECT c FROM Car c WHERE c.status = :status " +
            "AND c.carId NOT IN (" +
            "   SELECT r.assignedCar.carId FROM RentalContract r " + 
            "   WHERE r.isTerminated = false " +
            "   AND ((r.startDate BETWEEN :start AND :end) OR (r.endDate BETWEEN :start AND :end))" +
            ")"
        );

        if (brandId != null) {
            queryStr.append(" AND c.brand.id = :brandId");
        }

        TypedQuery<Car> query = em.createQuery(queryStr.toString(), Car.class);
        query.setParameter("status", CarStatus.AVAILABLE);
        query.setParameter("start", start);
        query.setParameter("end", end);
        
        if (brandId != null) {
            query.setParameter("brandId", brandId);
        }

        return query.getResultList();
    }

    /**
     * 2. Estimate Cost
     * URL: GET /rental/estimate?carId=1&days=3&hours=0&insurance=true
     */
    @GetMapping("/rental/estimate")
    public BigDecimal estimateRentalCost(
            @RequestParam Long carId, 
            @RequestParam int days, 
            @RequestParam int hours, 
            @RequestParam boolean insurance) {
        
        Car car = em.find(Car.class, carId);
        if (car == null) throw new IllegalArgumentException("Car not found");

        BigDecimal cost = car.calculateEstimate(hours, days); 

        if (insurance) {
            int totalInsuranceDays = days + (hours > 0 ? 1 : 0);
            BigDecimal insuranceCost = INSURANCE_DAILY_RATE.multiply(BigDecimal.valueOf(totalInsuranceDays));
            cost = cost.add(insuranceCost);
        }

        return cost;
    }

    /**
     * 3. Get Driver's Active Rentals
     * URL: GET /rental/driver/{id}
     */
    @GetMapping("/rental/driver/{id}")
    public List<RentalContract> getDriverActiveRentals(@PathVariable("id") Long driverId) {
        return em.createQuery(
            "SELECT r FROM RentalContract r WHERE r.driver.userId = :uid AND r.isTerminated = false AND r.endDate > CURRENT_TIMESTAMP", 
            RentalContract.class)
            .setParameter("uid", driverId)
            .getResultList();
    }

    /**
     * 4. Create Contract
     * URL: POST /rental/create
     */
    @PostMapping("/rental/create")
    public RentalContract createRentalContract(
            @RequestParam Long driverId, 
            @RequestParam Long carId, 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start, 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end, 
            @RequestParam boolean insurance) {

        // Check availability strictly again before saving
        boolean isAvailable = findAvailableCars(start, end, null)
                              .stream()
                              .anyMatch(c -> c.getCarId() == carId);
        
        if (!isAvailable) {
            throw new IllegalStateException("Car is not available for selected dates.");
        }

        Driver driver = em.find(Driver.class, driverId);
        Car car = em.find(Car.class, carId);

        RentalContract contract = new RentalContract();
        contract.setDriver(driver);
        contract.setAssignedCar(car);
        contract.setStartDate(start);
        contract.setEndDate(end);
        contract.setInsuranceEnabled(insurance);

        // 1. Calculate Base Cost (Using simplified math for demo)
        Duration duration = Duration.between(start, end);
        long days = duration.toDays();
        BigDecimal baseCost = car.getPricePerDay().multiply(BigDecimal.valueOf(days));
        
        contract.setTotalAmount(baseCost);
        
        // 2. Create INITIAL Payment
        // Initial Payment
        Payment initialPayment = new Payment();
        initialPayment.setAmount(baseCost);
        initialPayment.setMethod(PaymentMethod.CREDIT_CARD);
        initialPayment.setStatus(PaymentStatus.PENDING);
        initialPayment.setType(PaymentType.INITIAL);
        contract.addPayment(initialPayment);

        // 3. Handle Insurance Immediately if selected
        if (insurance) {
            BigDecimal insuranceCost = INSURANCE_DAILY_RATE.multiply(BigDecimal.valueOf(days));
            Payment insurancePayment = new Payment();
            insurancePayment.setAmount(insuranceCost);
            insurancePayment.setMethod(PaymentMethod.CREDIT_CARD);
            insurancePayment.setStatus(PaymentStatus.PENDING);
            insurancePayment.setType(PaymentType.INSURANCE);
            insurancePayment.setRentalContract(contract);
            contract.addPayment(insurancePayment);
            contract.setTotalAmount(contract.getTotalAmount().add(insuranceCost));
        }

        em.persist(contract);
        return contract;
    }

    /**
     * 5. Toggle Car Sharing
     * URL: PUT /rental/{id}/share
     */
    @PutMapping("/rental/{id}/share")
    public RentalContract toggleCarSharing(@PathVariable("id") Long contractId) {
        RentalContract contract = em.find(RentalContract.class, contractId);
        if (contract == null) throw new IllegalArgumentException("Contract not found");
        
        contract.setSharingAgreed(!contract.isSharingAgreed());
        em.merge(contract);
        return contract;
    }

    /**
     * 6. Toggle Insurance
     * URL: PUT /rental/{id}/insurance
     */
    @PutMapping("/rental/{id}/insurance")
    public RentalContract toggleInsurance(@PathVariable("id") Long contractId) {
RentalContract contract = em.find(RentalContract.class, contractId);
        if (contract == null || contract.isTerminated()) throw new IllegalArgumentException("Invalid Contract");

        boolean newState = !contract.isInsuranceEnabled();
        contract.setInsuranceEnabled(newState);

        if (newState) {
            // ENABLE: Create new Insurance Payment
            long days = Duration.between(contract.getStartDate(), contract.getEndDate()).toDays();
            BigDecimal insuranceCost = INSURANCE_DAILY_RATE.multiply(BigDecimal.valueOf(days));

            Payment p = new Payment();
            p.setAmount(insuranceCost);
            p.setMethod(PaymentMethod.CREDIT_CARD);
            p.setStatus(PaymentStatus.PENDING);
            p.setType(PaymentType.INSURANCE);
            p.setRentalContract(contract);
            contract.addPayment(p);
            contract.setTotalAmount(contract.getTotalAmount().add(insuranceCost));

        } else {
            // DISABLE: Find existing Insurance payment and Refund it (Mark as REFUNDED)
            Optional<Payment> insurancePayment = contract.getPayments().stream()
                .filter(p -> p.getType() == PaymentType.INSURANCE && p.getStatus() == PaymentStatus.COMPLETED)
                .findFirst();

            if (insurancePayment.isPresent()) {
                Payment p = insurancePayment.get();
                p.refund();
                
                // Update Contract Total (Subtract the refunded amount)
                contract.setTotalAmount(contract.getTotalAmount().subtract(p.getAmount()));
            }
        }
        
        em.merge(contract);
        return contract;
    }

    /**
     * 7. Extend Rental
     * URL: PUT /rental/{id}/extend?hours=2
     */
    @PutMapping("/rental/{id}/extend")
    public RentalContract extendRental(@PathVariable("id") Long contractId, @RequestParam int hours) {
        RentalContract contract = em.find(RentalContract.class, contractId);
        
        // Update End Date
        contract.setEndDate(contract.getEndDate().plusHours(hours));

        // Calculate Cost of Extension
        BigDecimal extensionCost = contract.getAssignedCar().getPricePerHour().multiply(BigDecimal.valueOf(hours % 24))
                                    .add(contract.getAssignedCar().getPricePerDay().multiply(BigDecimal.valueOf(hours / 24)));

        // Create specific EXTENSION payment
        Payment extensionPayment = new Payment();
        extensionPayment.setAmount(extensionCost);
        extensionPayment.setMethod(PaymentMethod.CREDIT_CARD);
        extensionPayment.setStatus(PaymentStatus.PENDING);
        extensionPayment.setType(PaymentType.EXTENSION);
        extensionPayment.setRentalContract(contract);
        contract.addPayment(extensionPayment);
        
        contract.setTotalAmount(contract.getTotalAmount().add(extensionCost));
        
        em.merge(contract);
        return contract;
    }

    /**
     * 8. Complete Rental (Normal Return)
     * URL: PUT /rental/{id}/complete
     */
    @PutMapping("/rental/{id}/complete")
    public RentalContract completeCarRental(@PathVariable("id") Long contractId) {
        RentalContract contract = em.find(RentalContract.class, contractId);
        contract.setActualReturnDate(LocalDateTime.now());
        contract.setTerminated(true);

        checkOverdue(contract); // Updated logic inside

        contract.getAssignedCar().setStatus(CarStatus.AVAILABLE);
        em.merge(contract);
        return contract;
    }

    /**
     * 9. Terminate (Cancellation)
     * URL: PUT /rental/{id}/terminate
     */
    @PutMapping("/rental/{id}/terminate")
    public RentalContract terminate(@PathVariable("id") Long contractId) {
        RentalContract contract = em.find(RentalContract.class, contractId);
        
        contract.setTerminated(true);
        contract.setActualReturnDate(LocalDateTime.now());
        
        // Loop through ALL payments and mark COMPLETED ones as REFUNDED
        for (Payment p : contract.getPayments()) {
            if (p.getStatus() == PaymentStatus.COMPLETED) {
                if (p.refund() == false) {
                    throw new IllegalStateException("Failed to refund payment ID: " + p.getPaymentId());
                }
            }
        }
        
        // Total Amount becomes 0 effectively (or tracks refunded history depending on business logic)
        contract.setTotalAmount(BigDecimal.ZERO);

        contract.getAssignedCar().setStatus(CarStatus.AVAILABLE);
        em.merge(contract);
        return contract;
    }

    /**
     * 10. Get Unpaid Payments
     * URL: GET /rental/payment/unpaid/{contractId}
     * Returns a list of payments that are PENDING or FAILED for a specific contract.
     */
    @GetMapping("/rental/payment/unpaid/{contractId}")
    public List<Payment> getUnpaidPayments(@PathVariable("contractId") Long contractId) {
        return em.createQuery(
            "SELECT p FROM Payment p WHERE p.rentalContract.contractId = :cid " +
            "AND p.status IN (:status1, :status2)", Payment.class)
            .setParameter("cid", contractId)
            .setParameter("status1", PaymentStatus.PENDING)
            .setParameter("status2", PaymentStatus.FAILED)
            .getResultList();
    }

    /**
     * 11. Process Payment
     * URL: POST /rental/payment/process/{paymentId}
     * Simulates the bank transaction.
     * - If successful -> Status becomes COMPLETED.
     * - If fails -> Status becomes FAILED.
     */
    @PostMapping("/rental/payment/process/{paymentId}")
    public Payment processPayment(@PathVariable("paymentId") Long paymentId) {
        Payment payment = em.find(Payment.class, paymentId);
        if (payment == null) {
            throw new IllegalArgumentException("Payment not found");
        }

        if (payment.getStatus() == PaymentStatus.COMPLETED) {
            throw new IllegalStateException("Payment is already completed.");
        }

        if (payment.process()) {
            payment.setStatus(PaymentStatus.COMPLETED);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
        }

        em.merge(payment);
        return payment;
    }

    // --- Helper Methods (Internal) ---

    private void checkOverdue(RentalContract contract) {
        LocalDateTime expected = contract.getEndDate();
        LocalDateTime actual = contract.getActualReturnDate();

        // overdue buffer 2 hours
        if (actual != null && actual.isAfter(expected.plusHours(2))) {

            // STRICT RULE: Check if a penalty already exists
            boolean penaltyExists = contract.getPayments().stream()
                .anyMatch(p -> p.getType() == PaymentType.PENALTY);
            
            if (penaltyExists) {
                return; // Stop. Only one penalty allowed.
            }

            long overdueDays = Duration.between(expected, actual).toDays() + 1;
            BigDecimal penaltyAmount = OVERDUE_PENALTY_RATE.multiply(BigDecimal.valueOf(overdueDays));

            Payment penalty = new Payment();
            penalty.setAmount(penaltyAmount);
            penalty.setMethod(PaymentMethod.CREDIT_CARD);
            penalty.setStatus(PaymentStatus.PENDING);
            penalty.setType(PaymentType.PENALTY);
            penalty.setRentalContract(contract);
            contract.addPayment(penalty);
            contract.setTotalAmount(contract.getTotalAmount().add(penaltyAmount));
        }
    }
}
