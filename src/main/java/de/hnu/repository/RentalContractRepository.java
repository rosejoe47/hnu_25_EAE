package de.hnu.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import de.hnu.data.Car;
import de.hnu.data.CarStatus;
import de.hnu.data.Payment;
import de.hnu.data.RentalContract;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Transactional
@Repository
public class RentalContractRepository {

    @PersistenceContext
    private EntityManager em;

    public List<Car> findAvailableCars(
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start, 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end, 
            Optional<Long> brandId) {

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
        
        if (brandId.isEmpty() == false) {
            query.setParameter("brandId", brandId.get());
        }

        return query.getResultList();
    }

      public List<RentalContract> getDriverActiveRentals( Long driverId) {
        return em.createQuery(
            "SELECT r FROM RentalContract r WHERE r.driver.userId = :uid AND r.isTerminated = false AND r.endDate > CURRENT_TIMESTAMP", 
            RentalContract.class)
            .setParameter("uid", driverId)
            .getResultList();
    }

    public List<Payment> getPaymentsByContractId(long contractId) {
        return em.createQuery(
            "SELECT p FROM Payment p WHERE p.rentalContract.contractId = :cid ", Payment.class)
            .setParameter("cid", contractId)
            .getResultList();
    }

    public Payment getPaymentById(long paymentId) {
        return em.find(Payment.class, paymentId);
    }

    public RentalContract getRentalContractById(long contractId) {
        return em.find(RentalContract.class, contractId);
    }

    public RentalContract createContract(RentalContract contract) {
        em.persist(contract);
        return contract;
    }

    public RentalContract updateContract(RentalContract contract) {
        em.merge(contract);
        return contract;
    }

    public Payment updatePayment(Payment payment) {
        return em.merge(payment);
    }

}
