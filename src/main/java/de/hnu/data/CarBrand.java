package de.hnu.data;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/* Represents a car brand in the system. 
+------------------------------------------------------+
|                      CarBrand                        |
+------------------------------------------------------+
| - id: Long                                           |
| - name: String                                       |
| - countryOfOrigin: String                            |
| - logoUrl: String                                    |
+------------------------------------------------------+
| + getCars(): List<Car>                             |
+------------------------------------------------------+
*/

@Entity
@Table(name = "CAR_BRAND")
public class CarBrand {

    @Id
    @GeneratedValue
    @Column(nullable = false, updatable = false, comment = "Primary key for CarBrand entity")
    private long id;

    @Column(length = 40, nullable = false, unique = true, comment = "Brand name (e.g., BMW, Audi)")
    private String name;

    // One brand can have many cars
    @OneToMany(mappedBy = "brand", fetch = FetchType.LAZY)
    private List<Car> cars = new ArrayList<>();

    // Required by JPA
    public CarBrand() {}

    public CarBrand(String name) {
        this.name = name;
    }

    // ----------------------------
    // Business / domain methods
    // ----------------------------

    /**
     * Returns all cars belonging to this brand.
     */
    public List<Car> getCars() {
        return cars;
    }

    // ----------------------------
    // Getters / Setters
    // ----------------------------

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    protected void setCars(List<Car> cars) {
        this.cars = cars;
    }
}
