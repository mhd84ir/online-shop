package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.example.model.CardInfo;
import org.example.model.GatewayResult;
import org.example.model.Money;
import org.example.model.exception.BusinessRuleViolationException;
import org.example.service.PaymentGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * What every {@link PaymentGateway} promises, whatever the bank decides. Each implementation extends this class,
 * which shows that the implementations can replace each other (Liskov substitution).
 */
abstract class PaymentGatewayContractTest {

    private static final CardInfo CARD = CardInfo.of("6037991112345678");

    private PaymentGateway gateway;
    private final List<GatewayResult> delivered = new ArrayList<>();

    abstract PaymentGateway createGateway();

    @BeforeEach
    void setUp() {
        gateway = createGateway();
        gateway.setResultListener(delivered::add);
    }

    @Test
    void everyTransactionGetsItsOwnIdentifier() {
        String first = gateway.createTransaction("order-1", Money.of(100));
        String second = gateway.createTransaction("order-1", Money.of(100));

        assertNotEquals(first, second);
    }

    @Test
    void submittingACardDeliversExactlyOneResultForThatTransaction() {
        String transactionId = gateway.createTransaction("order-1", Money.of(100));

        gateway.submitCard(transactionId, CARD);

        assertEquals(1, delivered.size());
        assertEquals(transactionId, delivered.get(0).transactionId());
    }

    @Test
    void anUnknownTransactionIsRejectedAndNobodyIsNotified() {
        assertThrows(BusinessRuleViolationException.class, () -> gateway.submitCard("TX-UNKNOWN", CARD));

        assertTrue(delivered.isEmpty());
    }

    @Test
    void aTransactionCanBeSubmittedOnlyOnce() {
        String transactionId = gateway.createTransaction("order-1", Money.of(100));
        gateway.submitCard(transactionId, CARD);

        assertThrows(BusinessRuleViolationException.class, () -> gateway.submitCard(transactionId, CARD));

        assertEquals(1, delivered.size());
    }

    @Test
    void aNewListenerReplacesTheOldOne() {
        List<GatewayResult> other = new ArrayList<>();
        gateway.setResultListener(other::add);
        String transactionId = gateway.createTransaction("order-1", Money.of(100));

        gateway.submitCard(transactionId, CARD);

        assertTrue(delivered.isEmpty());
        assertEquals(1, other.size());
    }
}
