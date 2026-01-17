package de.hnu.data;

public enum PaymentType {
    INITIAL,        // First payment upon booking
    INSURANCE,      // Optional insurance fee
    EXTENSION,      // Payment for extending days
    PENALTY,        // Late return fee (Max 1 per contract)
    OTHER
}
