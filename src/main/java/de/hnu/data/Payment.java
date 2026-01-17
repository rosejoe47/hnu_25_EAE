package de.hnu.data;

/*
 * Represents a payment in the system.
+------------------------------------------------------+
|                       Payment                        |
+------------------------------------------------------+
| - paymentId: Long                                    |
| - amount: BigDecimal                                 |
| - timestamp: DateTime                                |
| - method: PaymentMethod {CREDIT_CARD, PAYPAL, CASH}  |
| - status: PaymentStatus                              |
+------------------------------------------------------+
| + processPayment(): boolean                          |
| + refund(): boolean                                  |
| + generateInvoice(): File                            |
+------------------------------------------------------+
 */

public class Payment {

}
