package de.hnu.data;
/*
 * User.java
 * Represents a user in the system.
 +------------------------------------------------------+
 |                        User                          |
 +------------------------------------------------------+
 | - id: Long                                           |
 | - name: String                                       |
 | - phoneNumber: String                                |
 | - role: UserRole                                     |
 | - activated: boolean                                 |
 +------------------------------------------------------+
 | + deactivate(): void                                 |
 | + registerAsDriver(driverLicense: String): Driver    |
 | + switchRole(newRole: UserRole): void                |
 +------------------------------------------------------+
 */

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
public class User {
    @jakarta.persistence.Id
    @jakarta.persistence.GeneratedValue
    private long id;
    private String name;
    private String phoneNumber;
    @Enumerated(EnumType.ORDINAL)
    private UserRole role;
    private boolean activated;

    public User() {}

    public User(String name, String phoneNumber, UserRole role) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.role = role;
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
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
}

