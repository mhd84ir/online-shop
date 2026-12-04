package org.example.service;

/** The recovery link as "sent" to the customer's e-mail or phone (the delivery itself is simulated). */
public record RecoveryMessage(String destination, String token) {
}
