package de.hnu.data;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/* Represents a car brand in the system. 
+------------------------------------------------------+
|                      CarBrand                        |
+------------------------------------------------------+
| - id: Long                                           |
| - name: String                                       |
| - countryOfOrigin: String                            |
| - logoUrl: String                                    |
+------------------------------------------------------+
| + getModels(): List<Car>                             |
+------------------------------------------------------+
*/
@Entity
public class CarBrand {
    @Id
    private Long id;
}
