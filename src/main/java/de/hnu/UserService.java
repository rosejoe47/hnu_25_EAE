package de.hnu;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;


import de.hnu.data.Driver;
import de.hnu.data.Passenger;
import de.hnu.data.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/*
 * UserService class to manage user-related operations.
 * ===================================================================================
 * USER SERVICE
 * ===================================================================================
 * Responsible for managing Passenger and Driver entities.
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
 * | + updateDriverLicense(driverLicense: String): void   |
 * | + verifyDriver(): boolean                            |
 * +------------------------------------------------------+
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

    // User registrate as a passenger by default
    public User registerPassenger(String name, String nickName, String phoneNumber, String email, String password) {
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

    public User registerDriver(long userId, String driverLicense, Optional<String> nickName) {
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
        if (nickName == null || nickName.isEmpty()) {
            nickName = Optional.of( user.getPassengerProfile().getNickName() );
        }
        Driver newDriver = new Driver();
        newDriver.setNickName(nickName.get());
        newDriver.setDriverLicense(driverLicense);
        newDriver.setUser(user);
        user.setDriverProfile(newDriver);
        em.persist(newDriver);
        em.merge(user);
        return user;
    }

    public boolean verifyUserLogin(String phoneNumber, String password) {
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

    public Passenger getPassengerById(long id) {
        Passenger passenger = getUserById(id).getPassengerProfile();
        if (passenger == null) {
            throw new IllegalArgumentException("Passenger not found.");
        }
        return passenger;
    }

    public Driver getDriverById(long id) {
        Driver driver = getUserById(id).getDriverProfile();
        if (driver == null) {
            throw new IllegalArgumentException("Driver not found.");
        }
        return driver;
    }

    public void updateDriverLicense(long id, String driverLicense) {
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
    }

    public boolean verifyDriver(long id) {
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
