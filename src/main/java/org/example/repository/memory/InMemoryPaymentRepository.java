package org.example.repository.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.Payment;
import org.example.repository.PaymentRepository;

/** In-memory storage of the payment attempts. */
public class InMemoryPaymentRepository implements PaymentRepository {

    private final Map<String, Payment> paymentsByTransactionId = new HashMap<>();

    @Override
    public Optional<Payment> findByTransactionId(String transactionId) {
        return Optional.ofNullable(paymentsByTransactionId.get(transactionId));
    }

    @Override
    public void save(Payment payment) {
        paymentsByTransactionId.put(payment.getTransactionId(), payment);
    }
}
