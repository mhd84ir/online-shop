package org.example.repository;

import java.util.Optional;
import org.example.model.Payment;

/** Storage of the payment attempts, found by the transaction id the gateway knows them by. */
public interface PaymentRepository {

    Optional<Payment> findByTransactionId(String transactionId);

    void save(Payment payment);
}
