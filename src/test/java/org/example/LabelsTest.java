package org.example;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.example.cli.Labels;
import org.example.model.OrderStatus;
import org.example.model.PaymentStatus;
import org.example.model.Product;
import org.example.model.ProductOrdering;
import org.example.model.StandardProductOrdering;
import org.example.model.StockChangeReason;
import org.example.model.UserRole;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/** Every constant that is shown to the user must have a label in labels.properties. */
class LabelsTest {

    @Test
    void everyEnumConstantHasALabel() {
        for (Enum<?> constant : allConstants()) {
            assertNotEquals(constant.name(), Labels.of(constant), constant.getDeclaringClass() + "." + constant);
        }
    }

    @Test
    void everyStandardOrderingHasALabel() {
        for (ProductOrdering ordering : StandardProductOrdering.all()) {
            assertNotEquals(ordering.key(), Labels.of(ordering));
        }
    }

    @Test
    void anOrderingWithoutALabelIsShownByItsKey() {
        ProductOrdering custom = new ProductOrdering() {
            @Override
            public String key() {
                return "by-name";
            }

            @Override
            public java.util.Comparator<org.example.model.Product> comparator() {
                return java.util.Comparator.comparing(org.example.model.Product::getName);
            }
        };

        assertEquals("by-name", Labels.of(custom));
    }

    private static Enum<?>[] allConstants() {
        java.util.List<Enum<?>> all = new java.util.ArrayList<>();
        for (Class<? extends Enum<?>> type : java.util.List.of(
                UserRole.class, OrderStatus.class, PaymentStatus.class, StockChangeReason.class)) {
            all.addAll(java.util.Arrays.asList(type.getEnumConstants()));
        }
        return all.toArray(new Enum<?>[0]);
    }
}
