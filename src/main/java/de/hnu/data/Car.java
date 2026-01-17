package de.hnu.data;

/* Represents a car in the system. 
+------------------------------------------------------+
|                         Car                          |
+------------------------------------------------------+
| - carId: Long                                        |
| - modelName: String                                  |
| - plateNumber: String                                |
| - manufactureYear: int                               |
| - engineCapacityCC: int                              |
| - seatCount: int                                     |
| - hasNavigation: boolean                             |
| - otherFeatures: List<String>                        |
|                                                      |
| -- Strict Enums --                                   |
| - transmission: TransmissionType                     |
| - fuel: FuelType                                     |
| - status: CarStatus                                  |
|                                                      |
| -- Pricing --                                        |
| - pricePerHour: BigDecimal                           |
| - pricePerDay: BigDecimal                            |
+------------------------------------------------------+
| + isAvailableFor(startDate, endDate): boolean        |
| + calculateEstimate(hours, days): BigDecimal         |
| + addFeature(featureName): void                      |
+------------------------------------------------------+
*/

public class Car {

}
