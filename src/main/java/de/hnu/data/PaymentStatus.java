package de.hnu.data;

/*
 +---------------------+
 | <<Enumeration>>     |
 | PaymentStatus       
 +---------------------+
 | PENDING             |
 | COMPLETED           |
 | REFUNDED            |
 | FAILED              |
 +---------------------+
 */

public enum PaymentStatus {
    PENDING,    // Created but not yet charged
    COMPLETED,  // Successfully charged
    FAILED,     // Card declined / Error
    REFUNDED    // Money returned
}
