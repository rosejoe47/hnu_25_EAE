package de.hnu.data;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

/*
*   Represents a driver in the system.
* +------------------------------------------------------+
 * |                      Driver                          |
 * +------------------------------------------------------+
 * | - userId: long                                       |
 * | - nickName: String                                   |
 * | - driverLicense: String                              |
 * | - isVerified: boolean                                |
 * +------------------------------------------------------+
 * | + requestRental(car, dates): RentalContract          |
 * | + updateDriverLicense(driverLicense: String): void   |
 * | + verifyDriver(): boolean                            |
 * +------------------------------------------------------+
 */

@Entity
public class Driver {
    @Id
    private long userId;
    @Column(length = 30, nullable = false, columnDefinition = "VARCHAR(30)", comment = "Driver's nickname")
    private String nickName;
    @Column(length = 50, nullable = false, unique = true, columnDefinition = "VARCHAR(50)", comment = "Driver's license number")
    private String driverLicense;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE", comment = "Indicates if the driver has been verified")
    private boolean isVerified;

    @OneToOne
    @MapsId
    @JoinColumn(name = "USERID") // This creates the actual Foreign Key column in the Driver table
    @JsonIgnore
    private User user;


    // Relationships
    @OneToMany(mappedBy = "driver", fetch=FetchType.LAZY, cascade=CascadeType.PERSIST)
    private List<RentalContract> rentalContracts;

    public Driver() {
        // Default constructor for JPA
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getDriverLicense() {
        return driverLicense;
    }

    public void setDriverLicense(String driverLicense) {
        this.driverLicense = driverLicense;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean isVerified) {
        this.isVerified = isVerified;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
