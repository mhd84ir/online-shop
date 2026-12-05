package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.example.model.Category;
import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.ProductOrdering;
import org.example.model.StandardProductOrdering;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.filter.ProductCriterion;
import org.example.service.PaymentResultHandler;
import org.example.service.ProductCatalog;
import org.example.service.SimulatedPaymentGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Shows that new filters and new orderings are added as new classes, not by editing the catalog. */
class CatalogExtensibilityTest {

    private static final ProductOrdering BY_NAME = new ProductOrdering() {
        @Override
        public String key() {
            return "by-name";
        }

        @Override
        public Comparator<Product> comparator() {
            return Comparator.comparing(Product::getName);
        }
    };

    private ProductCatalog catalog;

    @BeforeEach
    void setUp() {
        List<ProductOrdering> orderings = new ArrayList<>(StandardProductOrdering.all());
        orderings.add(BY_NAME);
        catalog = new ShopFixture(ShopServices.inMemory(new SimulatedPaymentGateway(),
                PaymentResultHandler.standardChecks(), orderings)).catalog;
    }

    @Test
    void aCustomOrderingIsOfferedAndApplied() {
        List<Product> sorted = catalog.sortProducts(catalog.listActiveProducts(), BY_NAME);

        assertTrue(catalog.availableOrderings().contains(BY_NAME));
        for (int i = 1; i < sorted.size(); i++) {
            assertTrue(sorted.get(i - 1).getName().compareTo(sorted.get(i).getName()) <= 0);
        }
    }

    @Test
    void anOrderingThatWasNotRegisteredIsRefused() {
        ProductOrdering unknown = new ProductOrdering() {
            @Override
            public String key() {
                return "unknown";
            }

            @Override
            public Comparator<Product> comparator() {
                return Comparator.comparing(Product::getName);
            }
        };

        assertThrows(ValidationException.class, () -> catalog.sortProducts(catalog.listActiveProducts(), unknown));
        assertThrows(ValidationException.class, () -> catalog.sortProducts(catalog.listActiveProducts(), null));
    }

    @Test
    void aCustomCriterionFiltersWithoutAnyChangeToProductFilter() {
        ProductCriterion cheap = product -> product.getPrice().amount() < 5_000_000;

        List<Product> result = catalog.filterProducts(ProductFilter.none().with(cheap));

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(p -> p.getPrice().amount() < 5_000_000));
    }

    @Test
    void criteriaAreCombinedWithAnd() {
        Category accessories = catalog.listActiveProducts().stream()
                .filter(p -> p.getName().contains("Logitech") || p.getBrand().equals("لاجیتک"))
                .findFirst().orElseThrow().getCategory();

        List<Product> result = catalog.filterProducts(ProductFilter.none()
                .inCategory(accessories.getId())
                .with(product -> product.getPrice().amount() < 2_000_000));

        assertEquals(1, result.size());
    }

    @Test
    void aCriterionThatNamesAMissingCategoryIsRejected() {
        assertThrows(NotFoundException.class, () -> catalog.filterProducts(ProductFilter.none().inCategory("nope")));
    }
}
