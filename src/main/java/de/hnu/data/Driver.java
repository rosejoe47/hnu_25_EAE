package de.hnu.data;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

/*
*   Represents a driver in the system.
+------------------------------------------------------+
|                        Driver                        |
+------------------------------------------------------+
| - id: Long                                           |
| - name: String                                       |
| - licenseNumber: String                              |
| - user: User                                         |
+------------------------------------------------------+
| + startRental(trip: Trip): void                      |
| + completeRental(trip: Trip): void                   |
| + signContract(car: Car, duration: int): Contract    |
+------------------------------------------------------+
 */

@Entity
public class Driver {
    @Id @GeneratedValue
    private long id;
    @OneToOne
    private User profile;

    public Driver() {}

    public Driver(User profile) {
        this.profile = profile;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public User getProfile() {
        return profile;
    }

    public void setProfile(User profile) {
        this.profile = profile;
    }
}
