package de.hnu.data;

/* Represents a car in the system. 
+------------------------------------------------------+
|                         Car                          |
+------------------------------------------------------+
| - carId: Long                                        |
| - modelName: String                                  |
| - plateNumber: String                                |
| - manufactureYear: int                               |
| - engineCapacityCC: int                              |
| - seatCount: int                                     |
| - hasNavigation: boolean                             |
| - otherFeatures: List<String>                        |
|                                                      |
| -- Strict Enums --                                   |
| - transmission: TransmissionType                     |
| - fuel: FuelType                                     |
| - status: CarStatus                                  |
|                                                      |
| -- Pricing --                                        |
| - pricePerHour: BigDecimal                           |
| - pricePerDay: BigDecimal                            |
+------------------------------------------------------+
| + isAvailableFor(startDate, endDate): boolean        |
| + calculateEstimate(hours, days): BigDecimal         |
| + addFeature(featureName): void                      |
+------------------------------------------------------+
*/

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "CAR")
public class Car {

    @Id
    @GeneratedValue
    @Column(nullable = false, updatable = false, comment = "Primary key for Car entity")
    private long carId;

    @Column(length = 60, nullable = false, comment = "Model name (e.g., Volkswagen Polo)")
    private String modelName;

    @Column(length = 20, unique = true, nullable = false, comment = "Unique license plate number")
    private String plateNumber;

    @Column(nullable = false, comment = "Manufacture year (e.g., 2020)")
    private int manufactureYear;

    @Column(nullable = false, comment = "Engine capacity in CC (e.g., 1998)")
    private int engineCapacityCC;

    @Column(nullable = false, comment = "Number of seats")
    private int seatCount;

    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE", comment = "Car has built-in navigation")
    private boolean hasNavigation;

    // --- Strict Enums ---
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransmissionType transmission;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CarStatus status;

    // --- Pricing ---
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerHour;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerDay;

    // --- Features list (stored in a separate table) ---
    @ElementCollection
    @CollectionTable(name = "CAR_FEATURE", joinColumns = @JoinColumn(name = "car_id"))
    @Column(name = "feature", length = 50, nullable = false)
    private List<String> otherFeatures = new ArrayList<>();

    // Relationships
    @ManyToOne(optional = false, cascade=CascadeType.PERSIST)
    @JoinColumn(name = "brand_id", nullable = false)
    @JsonIgnoreProperties("cars")
    private CarBrand brand;

    @OneToMany(mappedBy = "assignedCar", cascade = CascadeType.PERSIST)
    private List<RentalContract> rentalContracts = new ArrayList<>();

    // JPA requires a no-args constructor
    public Car() {}

    public Car(
            String modelName,
            String plateNumber,
            int manufactureYear,
            int engineCapacityCC,
            int seatCount,
            boolean hasNavigation,
            TransmissionType transmission,
            BigDecimal pricePerHour,
            BigDecimal pricePerDay
    ) {
        this.modelName = modelName;
        this.plateNumber = plateNumber;
        this.manufactureYear = manufactureYear;
        this.engineCapacityCC = engineCapacityCC;
        this.seatCount = seatCount;
        this.hasNavigation = hasNavigation;
        this.transmission = transmission;

        // Default status: available
        this.status = CarStatus.AVAILABLE;

        this.pricePerHour = pricePerHour;
        this.pricePerDay = pricePerDay;
    }

    // ----------------------------
    // Business methods (domain logic)
    // ----------------------------

    /**
     * Simplified availability check:
     * - returns true only if car status is AVAILABLE.
     */
    public boolean isAvailableFor(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate == null || endDate == null) return false;
        if (!endDate.isAfter(startDate)) return false;
        return this.status == CarStatus.AVAILABLE;
    }

    /**
     * Estimate = (hours * pricePerHour) + (days * pricePerDay)
     */
    public BigDecimal calculateEstimate(int hours, int days) {
        if (hours < 0 || days < 0) {
            throw new IllegalArgumentException("hours and days must be >= 0");
        }

        BigDecimal hourCost = pricePerHour.multiply(BigDecimal.valueOf(hours));
        BigDecimal dayCost = pricePerDay.multiply(BigDecimal.valueOf(days));

        return hourCost.add(dayCost).setScale(2, RoundingMode.HALF_UP);
    }

    public void addFeature(String featureName) {
        if (featureName == null || featureName.trim().isEmpty()) return;
        String clean = featureName.trim();

        // prevent duplicates (case-insensitive)
        boolean exists = otherFeatures.stream().anyMatch(f -> f.equalsIgnoreCase(clean));
        if (!exists) otherFeatures.add(clean);
    }

    // ----------------------------
    // Getters / Setters
    // ----------------------------

    public long getCarId() {
        return carId;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public void setPlateNumber(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    public int getManufactureYear() {
        return manufactureYear;
    }

    public void setManufactureYear(int manufactureYear) {
        this.manufactureYear = manufactureYear;
    }

    public int getEngineCapacityCC() {
        return engineCapacityCC;
    }

    public void setEngineCapacityCC(int engineCapacityCC) {
        this.engineCapacityCC = engineCapacityCC;
    }

    public int getSeatCount() {
        return seatCount;
    }

    public void setSeatCount(int seatCount) {
        this.seatCount = seatCount;
    }

    public boolean isHasNavigation() {
        return hasNavigation;
    }

    public void setHasNavigation(boolean hasNavigation) {
        this.hasNavigation = hasNavigation;
    }

    public List<String> getOtherFeatures() {
        return otherFeatures;
    }

    public TransmissionType getTransmission() {
        return transmission;
    }

    public void setTransmission(TransmissionType transmission) {
        this.transmission = transmission;
    }

    public CarStatus getStatus() {
        return status;
    }

    public void setStatus(CarStatus status) {
        this.status = status;
    }

    public BigDecimal getPricePerHour() {
        return pricePerHour;
    }

    public void setPricePerHour(BigDecimal pricePerHour) {
        this.pricePerHour = pricePerHour;
    }

    public BigDecimal getPricePerDay() {
        return pricePerDay;
    }

    public void setPricePerDay(BigDecimal pricePerDay) {
        this.pricePerDay = pricePerDay;
    }

    public void setBrand(CarBrand brand) {
        this.brand = brand;
    }

    public CarBrand getBrand() {
        return brand;
    }   
}

