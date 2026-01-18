package de.hnu.data;
/*
 * ==================================================================================
 * ENTITY: USER (BASE CLASS)
 * ==================================================================================
 * Represents the core identity for authentication. 
 * Holds shared personal data for both Passengers and Drivers.
 *
 * +------------------------------------------------------+
 * |                       User                           |
 * +------------------------------------------------------+
 * | - id: Long                                           |
 * | - name: String                                       |
 * | - nickName: String                                   |
 * | - phoneNumberHash: String                            |
 * | - email: String                                      |
 * | - passwordHash: String                               |
 * | - roles: Set<RoleType>  {PASSENGER, DRIVER, ADMIN}   |
 * | - activated: boolean                                 |
 * +------------------------------------------------------+
 * | + login(phoneNumber, password): boolean              |
 * | + updateProfile(name, nickName): void         |
 * | + registerDriverLicense(nickName, driverLicense: String): void |
 * | + switch (newRole: RoleType): void                   |
 * +------------------------------------------------------+
 */

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "APP_USER")
public class User {
    @Id
    @GeneratedValue
    @Column(nullable = false, updatable = false, comment = "Primary key for User entity", length = 30)
    private long id;
    @Column(length = 30, nullable = false)
    private String name;
    @Column(length = 15, unique = true, nullable = false, updatable = false, comment = "Primary contact phone number")
    private String phoneNumberHash;
    @Column(length = 50, unique = true, nullable = false, updatable = false)
    private String email;
    @Column(length = 200, nullable = false)
    private String passwordHash;
    @Enumerated(EnumType.ORDINAL)
    @Column(nullable = false, columnDefinition = "INT DEFAULT 0", comment = "0=PASSENGER,1=DRIVER")
    private UserRole role;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE", comment = "Indicates if the user account is active")
    private boolean activated;

    @OneToOne(mappedBy = "user", optional = false)
    @JsonIgnoreProperties("user")
    private Driver driverProfile;
    @OneToOne(mappedBy = "user", optional = true)
    @JsonIgnoreProperties("user")
    private Passenger passengerProfile;

    public User() {
        // Default constructor for JPA
    }

    public User(String name, String nickName, String phoneNumber) {
        this.name = name;
        this.phoneNumberHash = hashConfidential(phoneNumber);
        // Default role is PASSENGER
        this.role = UserRole.PASSENGER;
        this.activated = true;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNumberHash() {
        return phoneNumberHash;
    }

    public void setPhoneNumberHash(String phoneNumberHash) {
        this.phoneNumberHash = phoneNumberHash;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public boolean isActivated() {
        return activated;
    }

    public void setActivated(boolean activated) {
        this.activated = activated;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Driver getDriverProfile() {
        return driverProfile;
    }

    public void setDriverProfile(Driver driverProfile) {
        this.driverProfile = driverProfile;
    }

    public Passenger getPassengerProfile() {
        return passengerProfile;
    }

    public void setPassengerProfile(Passenger passengerProfile) {
        this.passengerProfile = passengerProfile;
    }

    public void switchRole(UserRole newRole) {
        this.role = newRole;
    }

    private String hashConfidential(String confidential) {
        // Simple hash simulation
        return Integer.toString(confidential.hashCode());
    }
}

