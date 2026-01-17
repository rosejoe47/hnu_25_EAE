package de.hnu;

import org.springframework.stereotype.Service;

/*
 * ===================================================================================
 * RENTAL SERVICE
 * ===================================================================================
 * Responsible for Car Rentals, Contracts, and "Car Sharing" toggles.
 *
 * TODO for Group Mates:
 * - This service handles the business logic for calculating costs.
 * - Ensure Car availability is checked BEFORE persisting a contract.
 *
 * PROPOSED FUNCTIONS LIST:
 * -----------------------------------------------------------------------------------
 *
 * 1. findAvailableCars(DateTime start, DateTime end, CarBrand brand)
 * - Query database for Cars that do NOT have a RentalDetail overlapping these dates.
 * - Returns List<Car>.
 *
 * 2. estimateRentalCost(Long carId, int durationDays)
 * - Retrieves the Car to get 'pricePerDay'.
 * - Returns BigDecimal (pricePerDay * durationDays).
 *
 * 3. createRentalContract(Long driverId, List<RentalDetailRequest> details)
 * - Creates a new RentalContract linked to the Driver.
 * - Iterates through requests to create RentalDetail objects.
 * - Validates that the Car is actually available for those dates.
 * - Calls entityManager.persist(contract).
 *
 * 4. enableCarSharing(Long rentalDetailId)
 * - Retrieves the RentalDetail.
 * - Sets isSharingAgreed = true.
 * - Logs that the driver is now willing to accept passengers on this rental.
 *
 * 5. disableCarSharing(Long rentalDetailId)
 * - Retrieves the RentalDetail.
 * - Sets isSharingAgreed = false.
 * - (Optional) Check if there are active Trips before disabling.
 *
 * 6. getDriverActiveRentals(Long driverId)
 * - Returns all RentalDetails where endDate > current_date.
 *
 * ===================================================================================
 */

@Service
public class RentalService {

}
