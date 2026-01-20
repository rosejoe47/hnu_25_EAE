package de.hnu.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import de.hnu.data.Car;
import de.hnu.data.CarBrand;
import de.hnu.data.CarStatus;
import de.hnu.data.TransmissionType;
import de.hnu.repository.CarRepository;

/*
 * ===================================================================================
 * CAR SERVICE
 * ===================================================================================
 * 1. createCarBrand(String name)
 * - Check if brand name already exists in DB
 * - Returns the saved CarBrand object.
 *
 * 2. createCar(Long brandId, String modelName, String plateNumber, ...)
 * - Finds the CarBrand by ID.
 * - Checks if license plate already exists.
 * - Creates a new Car entity and links it to the Brand.
 *
 * 3. Update Car Details
 * - Update existing car information.
 *
 * 4. maintainCar(Long carId, CarStatus status)
 * - Finds the Car by ID.
 * - Updates the status (e.g., AVAILABLE -> MAINTENANCE).
 *
 * 5. deleteCar(Long carId)
 * - Finds the Car by ID.
 * - Removes the car from the DB.
 * 
 * 6. Update Car Features (Add or Remove)
 * - specific method to manage the list of features.
 *
 * 7. getAllCars()
 * - Returns a list of all cars in the system.
 * 
 * 8. getCarsByBrand(Long brandId)
 * - Returns a list of all cars for a specific brand.
 *
 * ===================================================================================
 */

@RestController
@Service
public class CarService {
    @Autowired
    private CarRepository carRepository;

    // READ OPERATIONS

    @GetMapping("/cars")
    public List<Car> getAllCars() {
        return carRepository.getAllCars();
    }

    /**
     * Example URL: GET /cars/brand/1
     */
    @GetMapping("/cars/brand/{id}")
    public List<Car> getCarsByBrand(@PathVariable("id") long brandId) {
        return carRepository.getCarsByBrand(brandId);
    }

    @GetMapping("/car/{id}")
    public Car getCarById(@PathVariable("id") long id) {
        Car car = carRepository.getCarById(id);
        if (car == null) {
            throw new IllegalArgumentException("Car not found with ID: " + id);
        }
        return car;
    }

    // WRITE OPERATIONS

    /**
     * 1. Create a new Car Brand (e.g., "Toyota", "BMW")
     */
    @PostMapping("/brand/create")
    public CarBrand createCarBrand(@RequestParam String name) {
        // Check if brand already exists to avoid duplicates
        if (carRepository.getCarCountByName(name) > 0) {
            throw new IllegalArgumentException("Car Brand '" + name + "' already exists.");
        }
        return carRepository.createCarBrand(name);
    }

    /**
     * 2. Create a new Car and link it to a Brand
     */
    @PostMapping("/car/create")
    public Car createCar(
            @RequestParam Long brandId,
            @RequestParam String modelName,
            @RequestParam String plateNumber,
            @RequestParam int manufactureYear,
            @RequestParam int engineCC,
            @RequestParam int seatCount,
            @RequestParam BigDecimal pricePerDay) {

        // check if Brand exists
        CarBrand brand = carRepository.getCarBrandById(brandId);
        if (brand == null) {
            throw new IllegalArgumentException("Car Brand not found with ID: " + brandId);
        }

        // 2. check Plate Number is unique
        if (carRepository.getCarCountByPlateNumber(plateNumber) > 0) {
            throw new IllegalArgumentException("License plate '" + plateNumber + "' already exists.");
        }

        // 3. Create Car (Using default Transmission/Price for simplicity in this demo)
        Car newCar = carRepository.createCar(
                brand,
                modelName,
                plateNumber,
                manufactureYear,
                engineCC,
                seatCount,
                false, // hasNavigation default
                TransmissionType.AUTOMATIC, // default
                new BigDecimal("10.00"), // pricePerHour default
                pricePerDay);
        return newCar;
    }

    /**
     * 3. Update Car Details
     * Update existing car information.
     * Note: Parameters are optional (required=false), so you can update just one
     * field.
     */
    @PutMapping("/car/update/{id}")
    public Car updateCar(
            @PathVariable("id") long carId,
            @RequestParam(required = false) String plateNumber,
            @RequestParam(required = false) Integer seatCount,
            @RequestParam(required = false) BigDecimal pricePerDay,
            @RequestParam(required = false) BigDecimal pricePerHour,
            @RequestParam(required = false) Boolean hasNavigation,
            @RequestParam(required = false) TransmissionType transmission) {

        // 1. Find the existing car
        Car car = carRepository.getCarById(carId);
        if (car == null) {
            throw new IllegalArgumentException("Car not found with ID: " + carId);
        }

        // 2. Update Plate Number
        if (plateNumber != null && !plateNumber.isEmpty() && !plateNumber.equals(car.getPlateNumber())) {
            // If the plate is changing, make sure the new one isn't taken by someone else
            if (carRepository.getCarCountByPlateNumber(plateNumber) > 0) {
                throw new IllegalArgumentException("License plate '" + plateNumber + "' already exists.");
            }
            car.setPlateNumber(plateNumber);
        }

        // 3. Update numeric fields
        if (seatCount != null) {
            car.setSeatCount(seatCount);
        }

        if (pricePerDay != null) {
            car.setPricePerDay(pricePerDay);
        }

        if (pricePerHour != null) {
            car.setPricePerHour(pricePerHour);
        }

        // 4. Update boolean fields
        if (hasNavigation != null) {
            car.setHasNavigation(hasNavigation);
        }

        // 5. Update enum fields
        if (transmission != null) {
            car.setTransmission(transmission);
        }
        // 6. Save changes
        carRepository.updateCar(car);
        return car;
    }

    /**
     * 4. maintainCar (Update Status)
     */
    @PutMapping("/car/maintain/{id}")
    public Car maintainCar(@PathVariable("id") long carId, @RequestParam CarStatus newStatus) {
        Car car = carRepository.getCarById(carId);
        if (car == null) {
            throw new IllegalArgumentException("Car not found.");
        }

        // Update status
        car.setStatus(newStatus);

        // Update in DB
        carRepository.updateCar(car);
        return car;
    }

    /**
     * 5. Delete Car
     */
    @DeleteMapping("/car/delete/{id}")
    public String deleteCar(@PathVariable("id") long carId) {
        Car car = carRepository.getCarById(carId);
        if (car == null) {
            throw new IllegalArgumentException("Car not found.");
        }

        // Remove the car.
        carRepository.deleteCar(car);

        return "Car with ID " + carId + " and its history were deleted.";
    }

    /**
     * 6. Update Car Features (Add or Remove)
     * specific method to manage the list of features.
     * Usage:
     * - Add: PUT /car/features/1?feature=GPS&action=ADD
     * - Remove: PUT /car/features/1?feature=GPS&action=REMOVE
     */
    @PutMapping("/car/features/{id}")
    public Car updateCarFeatures(
            @PathVariable("id") long carId,
            @RequestParam String feature,
            @RequestParam(defaultValue = "ADD") String action) {

        Car car = carRepository.getCarById(carId);
        if (car == null) {
            throw new IllegalArgumentException("Car not found with ID: " + carId);
        }

        String featureClean = feature.trim();
        if (featureClean.isEmpty()) {
            return car; // Do nothing if empty
        }

        if ("REMOVE".equalsIgnoreCase(action)) {
            carRepository.removeCarFeature(car, featureClean);
        } else {
            carRepository.addCarFeature(car, featureClean);
        }

        // Save changes
        carRepository.updateCar(car);
        return car;
    }
}