package de.hnu.data;

/* Represents a trip in the system. 

+------------------------------------------------------+
|                         Trip                         |
+------------------------------------------------------+
| - id: Long                                           |
| - rentalContract: RentalContract                     |
| - driver: Driver                                     |
| - passenger: User                                    |
| // TODO: Implement User class in next sprint         | 
| - pickupTime: DateTime                               |
| - pickupLocation: String                             |
| - dropoffDestination: String                         |
| - status: TripStatus                                 |
| - fare: BigDecimal                                   |
+------------------------------------------------------+
| + calculateFare(): BigDecimal                        |
| + cancel(): boolean                                  |
| + updateStatus(newStatus: TripStatus): void          |
| + getDriverLocation(): Coordinates                   |
+------------------------------------------------------+
*/

public class Trip {

}
