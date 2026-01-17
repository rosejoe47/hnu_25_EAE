package de.hnu;

/*
 * UserService class to manage user-related operations.
 * ===================================================================================
 * USER SERVICE
 * ===================================================================================
 * Responsible for managing Passenger and Driver entities.
 *
 * TODO for Group Mates:
 * - Use @Transactional for create/update methods.
 * - Use entityManager.persist() for creating new users.
 * - Use entityManager.find() orcreateQuery() for retrieval.
 *
 * PROPOSED FUNCTIONS LIST:
 * -----------------------------------------------------------------------------------
 *
 * 1. registerPassenger(Passenger passenger)
 * - Check if phone number already exists in DB.
 * - If new, calls entityManager.persist(passenger).
 * - Returns the saved Passenger object with generated ID.
 *
 * 2. registerDriver(Driver driver)
 * - Check if license number or phone already exists.
 * - Validate DriverStatus is set to 'OFFLINE' by default.
 * - Calls entityManager.persist(driver).
 *
 * 3. findPassengerById(Long id)
 * - Uses entityManager.find(Passenger.class, id).
 * - Returns Passenger or throws EntityNotFoundException.
 *
 * 4. findDriverById(Long id)
 * - Uses entityManager.find(Driver.class, id).
 * - Returns Driver or throws EntityNotFoundException.
 *
 * 5. updateDriverStatus(Long driverId, DriverStatus newStatus)
 * - Retrieves driver, changes status (e.g., AVAILABLE/BUSY).
 * - Because of @Transactional, the change is auto-persisted at end of method.
 *
 * 6. verifyUserLogin(String phoneNumber, String password)
 * - (Optional) Returns boolean or User object if credentials match.
 *
 * ===================================================================================
 */

public class UserService {

}
