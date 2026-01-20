package de.hnu.repository;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import de.hnu.data.Driver;
import de.hnu.data.Passenger;
import de.hnu.data.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Transactional
@Repository
public class UserRepository {

    @PersistenceContext
    private EntityManager em;

    public User getUserById(long id) {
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

    public boolean isPhoneExist(String phoneNumber) {
         // Check if phone number already exists
        Long count = em.createQuery("SELECT COUNT(u) FROM User u WHERE u.phoneNumberHash = :phoneHash", Long.class)
                       .setParameter("phoneHash", Integer.toString(phoneNumber.hashCode()))
                       .getSingleResult();
        return count > 0;
    }

    public boolean isLicenseExist(String driverLicense) {
         // Check if driver license already exists
        Long count = em.createQuery("SELECT COUNT(d) FROM Driver d WHERE d.driverLicense = :license", Long.class)
                       .setParameter("license", driverLicense)
                       .getSingleResult();
        return count > 0;
    }

    public boolean isDriverLicenseExists(String driverLicense) {
        Long count = em.createQuery("SELECT COUNT(d) FROM Driver d WHERE d.driverLicense = :license", Long.class)
                       .setParameter("license", driverLicense)
                       .getSingleResult();
        return count > 0;
    }


    public boolean verifyUserLogin(String phoneNumber, String password) {
        // Simulate phoneNumber and password verification
        User user = em.createQuery("SELECT u FROM User u WHERE u.phoneNumberHash = :phoneHash", User.class)
                      .setParameter("phoneHash", Integer.toString(phoneNumber.hashCode()))
                      .getSingleResult();   
        return user.getPhoneNumberHash() != null && user.getPhoneNumberHash().equals(hashConfidential(phoneNumber)) &&
                user.getPasswordHash() != null && user.getPasswordHash().equals(hashConfidential(password));
    }

    public User createUser(String name, String nickName, String phoneNumber, String email, String password) {
        User newUser = new User(name, nickName, phoneNumber);
        newUser.setEmail(email);
        newUser.setPasswordHash(hashConfidential(password));
        em.persist(newUser);
        // Create and link Passenger profile
        createPassenger(newUser, nickName);
        return newUser;
    }

    private Passenger createPassenger(User user, String nickName) {
        // Create and link Passenger profile
        Passenger p = new Passenger();
        p.setNickName(nickName);
        p.setUser(user);
        user.setPassengerProfile(p);
        em.persist(p);
        em.merge(user);
        return p;
    }

    public Driver createDriver(User user, String nickName, String driverLicense) {
        Driver newDriver = new Driver();
        newDriver.setNickName(nickName);
        newDriver.setDriverLicense(driverLicense);
        newDriver.setUser(user);
        
        user.setDriverProfile(newDriver);
        em.persist(newDriver);
        em.merge(user);
        return newDriver;
    }

    public void updateDriver(Driver driver) {
        em.merge(driver);
    }

    public void updateUser(User user) {
        em.merge(user);
    } 

    private String hashConfidential(String confidential) {
        // Simple hash simulation
        return Integer.toString(confidential.hashCode());
    }
}
