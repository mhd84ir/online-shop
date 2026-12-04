package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.example.model.StockChange;
import org.example.model.StockChangeReason;
import org.example.model.StockLedger;
import org.example.model.exception.BusinessRuleViolationException;
import org.example.model.exception.ValidationException;
import org.junit.jupiter.api.Test;

/** The rules of the stock: never negative, and every change is recorded. */
class StockLedgerTest {

    @Test
    void theInitialQuantityCannotBeNegative() {
        assertThrows(ValidationException.class, () -> new StockLedger("p1", -1));
    }

    @Test
    void increasingAndDecreasingAreRecordedWithTheirReason() {
        StockLedger ledger = new StockLedger("p1", 5);

        ledger.increase(10, "manager");
        ledger.decrease(3, "manager");

        assertEquals(12, ledger.quantity());
        assertEquals(2, ledger.history().size());
        StockChange first = ledger.history().get(0);
        assertEquals(StockChangeReason.MANUAL_INCREASE, first.getReason());
        assertEquals(5, first.getOldQuantity());
        assertEquals(15, first.getNewQuantity());
        assertEquals(StockChangeReason.MANUAL_DECREASE, ledger.history().get(1).getReason());
    }

    @Test
    void aSaleIsRecordedAsSuch() {
        StockLedger ledger = new StockLedger("p1", 5);

        ledger.sell(2, "customer");

        assertEquals(3, ledger.quantity());
        assertEquals(StockChangeReason.ORDER_PAID, ledger.history().get(0).getReason());
        assertEquals("customer", ledger.history().get(0).getChangedByUserId());
    }

    @Test
    void theStockNeverGoesBelowZeroAndARefusedChangeLeavesNoTrace() {
        StockLedger ledger = new StockLedger("p1", 2);

        assertThrows(BusinessRuleViolationException.class, () -> ledger.decrease(3, "manager"));
        assertThrows(BusinessRuleViolationException.class, () -> ledger.sell(3, "customer"));

        assertEquals(2, ledger.quantity());
        assertTrue(ledger.history().isEmpty());
    }

    @Test
    void anAmountMustBePositive() {
        StockLedger ledger = new StockLedger("p1", 2);

        assertThrows(ValidationException.class, () -> ledger.increase(0, "manager"));
        assertThrows(ValidationException.class, () -> ledger.decrease(-1, "manager"));
        assertThrows(ValidationException.class, () -> ledger.sell(0, "customer"));
    }

    @Test
    void adjustingRecordsTheDifferenceAndSkipsUnchangedQuantities() {
        StockLedger ledger = new StockLedger("p1", 5);

        ledger.adjustTo(5, "manager");
        assertTrue(ledger.history().isEmpty());

        ledger.adjustTo(9, "manager");
        ledger.adjustTo(4, "manager");

        assertEquals(StockChangeReason.MANUAL_INCREASE, ledger.history().get(0).getReason());
        assertEquals(StockChangeReason.MANUAL_DECREASE, ledger.history().get(1).getReason());
        assertEquals(4, ledger.quantity());
        assertThrows(ValidationException.class, () -> ledger.adjustTo(-1, "manager"));
        assertEquals(4, ledger.quantity());
    }

    @Test
    void coversMeansAtLeastOneUnitAndEnoughStock() {
        StockLedger ledger = new StockLedger("p1", 3);

        assertTrue(ledger.covers(3));
        assertFalse(ledger.covers(4));
        assertFalse(ledger.covers(0));
        assertFalse(new StockLedger("p2", 0).covers(1));
        assertTrue(new StockLedger("p2", 0).isEmpty());
    }
}
