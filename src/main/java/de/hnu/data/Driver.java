package de.hnu.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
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
    @Column(length = 30, nullable = false)
    private String nickName;
    @Column(length = 50, nullable = false, unique = true)
    private String driverLicense;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE", comment = "Indicates if the driver has been verified")
    private boolean isVerified;

    @OneToOne
    @MapsId
    @JoinColumn(name = "USERID") // This creates the actual Foreign Key column in the Driver table
    private User user;


    // Additional relationships like trips can be added here
    // @OneToOne(mappedBy = "driver", optional = true)
    // private List<RentalContract> rentalContracts;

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
