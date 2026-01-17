package de.hnu;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import de.hnu.data.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DemoDataRunner implements CommandLineRunner {

    private final UserService userService;
    private final RentalService rentalService;

    @PersistenceContext
    private EntityManager entityManager;

    public DemoDataRunner(UserService userService, RentalService rentalService) {
        this.userService = userService;
        this.rentalService = rentalService;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("==========================================");
        System.out.println("      STARTING SYSTEM DEMO SCENARIO       ");
        System.out.println("==========================================");

        // -----------------------------------------------------------
        // STEP 0: PREPARE INVENTORY (Fake Data for the Demo)
        // -----------------------------------------------------------
        System.out.println("\n[1] Creating Fake Inventory...");
        
        // CarBrand toyota = new CarBrand();
        // toyota.setName("Toyota");
        // entityManager.persist(toyota); // Using EM directly for setup

        // Car camry = new Car();
        // camry.setModelName("Camry Hybrid");
        // camry.setPlateNumber("ABC-123");
        // camry.setPricePerDay(new BigDecimal("50.00"));
        // camry.setCarBrand(toyota);
        // camry.setStatus(CarStatus.AVAILABLE);
        // entityManager.persist(camry);
        
        // System.out.println(" -> Saved Car: " + camry.getModelName());

        // -----------------------------------------------------------
        // STEP 1: REGISTER USERS (Using User Service)
        // -----------------------------------------------------------
        System.out.println("\n[2] Registering Users...");

        // Passenger p1 = new Passenger();
        // p1.setName("Alice (The Passenger)");
        // p1.setPhoneNumber("555-0101");
        // userService.registerPassenger(p1);
        // System.out.println(" -> Registered Passenger: " + p1.getName());

        // Driver d1 = new Driver();
        // d1.setName("Bob (The Driver)");
        // d1.setLicenseNumber("LIC-9999");
        // d1.setStatus(DriverStatus.OFFLINE);
        // userService.registerDriver(d1);
        // System.out.println(" -> Registered Driver: " + d1.getName());

        // -----------------------------------------------------------
        // STEP 2: DRIVER RENTS A CAR (Using Rental Service)
        // -----------------------------------------------------------
        System.out.println("\n[3] Driver Bob is renting the Camry...");

        // // Driver wants it for 7 days starting now
        // LocalDateTime start = LocalDateTime.now();
        // LocalDateTime end = start.plusDays(7);

        // // Calculate Cost (Just showing the function works)
        // BigDecimal estimatedCost = rentalService.estimateRentalCost(camry.getId(), 7);
        // System.out.println(" -> Estimated Cost: $" + estimatedCost);

        // // Create the Rental Request (Pseudo-code for the list input)
        // List<RentalDetailRequest> requests = new ArrayList<>();
        // requests.add(new RentalDetailRequest(camry.getId(), start, end));

        // // Execute Contract
        // RentalContract contract = rentalService.createRentalContract(d1.getId(), requests);
        
        // // Grab the specific detail ID (the car allocation) for the next step
        // Long rentalDetailId = contract.getDetails().get(0).getId();
        // System.out.println(" -> Contract Signed! Contract ID: " + contract.getId());

        // -----------------------------------------------------------
        // STEP 3: ENABLE SHARING (The "Hybrid" Feature)
        // -----------------------------------------------------------
        System.out.println("\n[4] Bob decides to share the car for trips...");
        
        // rentalService.enableCarSharing(rentalDetailId);
        // System.out.println(" -> Car Sharing Enabled: TRUE");

        // -----------------------------------------------------------
        // STEP 4: VERIFICATION OUTPUT
        // -----------------------------------------------------------
        System.out.println("\n[5] Final Database State Verification:");
        
        // RentalDetail savedDetail = entityManager.find(RentalDetail.class, rentalDetailId);
        // System.out.println(" -> Checking DB... Is Sharing Active? " + savedDetail.isSharingAgreed());
        // System.out.println(" -> Checking DB... Car Status: " + savedDetail.getCar().getStatus());

        System.out.println("==========================================");
        System.out.println("           DEMO COMPLETED                 ");
        System.out.println("==========================================");
    }
}