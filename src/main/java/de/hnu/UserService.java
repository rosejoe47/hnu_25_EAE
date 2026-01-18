package de.hnu;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import de.hnu.data.Driver;
import de.hnu.data.Passenger;
import de.hnu.data.User;
import de.hnu.data.UserRole;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/*
 * UserService class to manage user-related operations.
 * ===================================================================================
 * USER SERVICE
 * ===================================================================================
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
 * 5. verifyUserLogin(String phoneNumber, String password)
 * - (Optional) Returns boolean or User object if credentials match.
 *
 * ===================================================================================
 * From User.java:
 * +------------------------------------------------------+
 * | + login(phoneNumber, password): boolean  -> 5        |
 * | + updateProfile(name, nickName): void -> next Sprint        |
 * | + registerDriverLicense(nickName, driverLicense: String): void  -> 2|
 * +------------------------------------------------------+
 * ===================================================================================
 * From Driver.java:
 * +------------------------------------------------------+
 * | + updateDriverLicense(driverLicense: String): Driver |
 * | + verifyDriver(): boolean                            |
 * +------------------------------------------------------+
 * ===================================================================================
 * 
 * USER SERVICE (API)
 * ===================================================================================
 * READ OPERATIONS:
 * 1. GET /user/{id}       - Get base User details.
 * 2. GET /passenger/{id}  - Get specifically Passenger profile.
 * 3. GET /driver/{id}     - Get specifically Driver profile.
 * WRITE OPERATIONS:
 * 4. POST /passenger/register  - Create a new User (starts as Passenger).
 * 5. POST /driver/register     - Upgrade an existing User to Driver.
 * 6. POST /user/login          - Verify credentials (returns true/false).
 * 7. PUT  /driver/license/{id} - Update a driver's license.
 * 8. PUT  /driver/verify/{id}  - Trigger verification check for a driver.
 * ===================================================================================
 */

@RestController
@Transactional
@Service
public class UserService {
    @PersistenceContext
    private EntityManager em;

    @GetMapping("/user/{id}")
    public User getUser(@PathVariable("id") long id) {
        return getUserById(id);
    }

   @GetMapping("/passenger/{id}")
    public Passenger getPassengerById(@PathVariable("id") long id) {
        Passenger passenger = getUserById(id).getPassengerProfile();
        if (passenger == null) {
            throw new IllegalArgumentException("Passenger not found.");
        }
        return passenger;
    }

    @GetMapping("/driver/{id}")
    public Driver getDriverById(@PathVariable("id") long id) {
        Driver driver = getUserById(id).getDriverProfile();
        if (driver == null) {
            throw new IllegalArgumentException("Driver not found.");
        }
        return driver;
    }

    // User registrate as a passenger by default
    /**
     * 1. Register New User (Default Role: Passenger)
     * URL: POST /passenger/register
     */
    @PostMapping("/passenger/register")
    public User registerPassenger(
            @RequestParam String name, 
            @RequestParam String nickName, 
            @RequestParam String phoneNumber, 
            @RequestParam String email, 
            @RequestParam String password) {
        // Check if phone number already exists
        Long count = em.createQuery("SELECT COUNT(u) FROM User u WHERE u.phoneNumberHash = :phoneHash", Long.class)
                       .setParameter("phoneHash", Integer.toString(phoneNumber.hashCode()))
                       .getSingleResult();
        if (count > 0) {
            throw new IllegalArgumentException("Phone number already registered.");
        }

        User newUser = new User(name, nickName, phoneNumber);
        newUser.setEmail(email);
        newUser.setPasswordHash(hashConfidential(password));
        em.persist(newUser);
        // Create and link Passenger profile
        Passenger p = new Passenger();
        p.setNickName(nickName);
        p.setUser(newUser);
        newUser.setPassengerProfile(p);
        em.persist(p);
        return newUser;
    }

    /**
     * 2. Register Driver Profile (Upgrades existing User)
     * URL: POST /driver/register
     */
    @PostMapping("/driver/register")
    public User registerDriver(
            @RequestParam long userId, 
            @RequestParam String driverLicense, 
            @RequestParam(required = false) String nickName) {
        User user = getUserById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }
        if (user.getDriverProfile() != null) {
            throw new IllegalArgumentException("User is already registered as a driver.");
        }
        // Check if driver license already exists
        Long count = em.createQuery("SELECT COUNT(d) FROM Driver d WHERE d.driverLicense = :license", Long.class)
                       .setParameter("license", driverLicense)
                       .getSingleResult();
        if (count > 0) {
            throw new IllegalArgumentException("Driver license already registered.");
        }
        String finalNickName = (nickName != null && !nickName.isEmpty()) 
                ? nickName 
                : user.getPassengerProfile().getNickName();
        Driver newDriver = new Driver();
        newDriver.setNickName(finalNickName);
        newDriver.setDriverLicense(driverLicense);
        newDriver.setUser(user);
        
        user.setDriverProfile(newDriver);
        em.persist(newDriver);
        em.merge(user);
        return user;
    }

    /**
     * 3. Verify Login
     * URL: POST /user/login
     */
    @PostMapping("/user/login")
    public boolean verifyUserLogin(
            @RequestParam String phoneNumber, 
            @RequestParam String password) {
        // Simulate phoneNumber and password verification
        if (phoneNumber == null || password == null) {
            return false;
        }
        User user = em.createQuery("SELECT u FROM User u WHERE u.phoneNumberHash = :phoneHash", User.class)
                      .setParameter("phoneHash", Integer.toString(phoneNumber.hashCode()))
                      .getSingleResult();   
        return user.getPhoneNumberHash() != null && user.getPhoneNumberHash().equals(hashConfidential(phoneNumber)) &&
                user.getPasswordHash() != null && user.getPasswordHash().equals(hashConfidential(password));
    }

    /**
     * 4. Update Driver License
     * URL: PUT /driver/license/{id}
     */
    @PutMapping("/driver/license/{id}")
    public Driver updateDriverLicense(
            @PathVariable("id") long id, 
            @RequestParam String driverLicense) {
        Driver driver = getUserById(id).getDriverProfile();
        // check if driver license already exists
        Long count = em.createQuery("SELECT COUNT(d) FROM Driver d WHERE d.driverLicense = :license", Long.class)
                       .setParameter("license", driverLicense)
                       .getSingleResult();
        if (count > 0) {
            throw new IllegalArgumentException("Driver license already registered.");
        }
        driver.setDriverLicense(driverLicense);
        driver.setVerified(false); // Re-verify after updating license
        // update verification status in DB
        em.merge(driver);
        return driver;
    }

    /**
     * 5. Verify Driver (Simulated API Check)
     * URL: PUT /driver/verify/{id}
     */
    @PutMapping("/driver/verify/{id}")
    public boolean verifyDriver(@PathVariable("id") long id) {
        Driver driver = getUserById(id).getDriverProfile();
        if (driver.isVerified()) {
            return true; // Already verified
        } else if (driver.getDriverLicense() != null && !driver.getDriverLicense().isEmpty()) {
            driver.setVerified(verifiedAPICheck(driver.getDriverLicense()));
        }
        // update verification status in DB
        em.merge(driver);
        return driver.isVerified();
    }

    /**
     * 6. Switch User Role
     * URL: PUT /user/switchRole/{id}/{role}
     */
    @PutMapping("/user/switchRole/{id}/{role}")
    public User switchUserRole(@PathVariable("id") long id, @PathVariable("role") String role) {
        User user = getUserById(id);
        UserRole newRole = role.equalsIgnoreCase("DRIVER") ? UserRole.DRIVER : UserRole.PASSENGER;
        if (newRole == user.getRole()) {
            return user; // No change needed
        } else if (newRole == UserRole.DRIVER) {
            // Upgrade to Driver
            if (user.getDriverProfile() == null) {
                throw new IllegalArgumentException("User must register as a driver first.");
            }
        } 
        user.setRole(newRole);
        em.merge(user);
        return user;
    }

    private User getUserById(long id) {
        User user = em.find(User.class, id);
        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }
        Passenger passenger = em.find(Passenger.class, id);
        if (passenger == null) {
            throw new IllegalArgumentException("Passenger not found.");
        }
        user.setPassengerProfile(passenger);
        Driver driver = em.find(Driver.class, id); 
        if (driver != null) {
            user.setDriverProfile(driver);
        }
        return user;
    }

    private boolean verifiedAPICheck(String driverLicense) {
        // Mock method to represent an external API check for driver verification
        return true; // Assume verification is successful
    }

    private String hashConfidential(String confidential) {
        // Simple hash simulation
        return Integer.toString(confidential.hashCode());
    }
}
